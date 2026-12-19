package com.example.templatespring.service;

import com.example.templatespring.dto.notificacao.response.NotificacaoResponse;
import com.example.templatespring.entity.Investimento;
import com.example.templatespring.entity.Notificacao;
import com.example.templatespring.entity.enums.StatusEntregaNotificacao;
import com.example.templatespring.entity.enums.StatusInvestimento;
import com.example.templatespring.entity.enums.TipoNotificacao;
import com.example.templatespring.entity.security.Usuario;
import com.example.templatespring.exception.RecursoNaoEncontradoException;
import com.example.templatespring.repository.InvestimentoRepository;
import com.example.templatespring.repository.NotificacaoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificacaoService {

    private final NotificacaoRepository notificacaoRepository;
    private final InvestimentoRepository investimentoRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public NotificacaoService(
            NotificacaoRepository notificacaoRepository,
            InvestimentoRepository investimentoRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {
        this.notificacaoRepository = notificacaoRepository;
        this.investimentoRepository = investimentoRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Transactional
    public Page<NotificacaoResponse> listar(Pageable pageable) {
        Usuario usuario = usuarioAutenticadoService.get();
        criarNotificacoesDeVencimento(usuario);
        return notificacaoRepository.findByUsuarioIdOrderByCriadaEmDesc(usuario.getId(), pageable)
                .map(this::mapear);
    }

    @Transactional
    public long contarNaoLidas() {
        Usuario usuario = usuarioAutenticadoService.get();
        criarNotificacoesDeVencimento(usuario);
        return notificacaoRepository.countByUsuarioIdAndLidaFalse(usuario.getId());
    }

    @Transactional
    public NotificacaoResponse marcarComoLida(UUID id) {
        Usuario usuario = usuarioAutenticadoService.get();
        Notificacao notificacao = buscarDoUsuario(id, usuario);
        notificacao.setLida(true);
        return mapear(notificacaoRepository.save(notificacao));
    }

    @Transactional
    public long marcarTodasComoLidas() {
        Usuario usuario = usuarioAutenticadoService.get();
        Page<Notificacao> notificacoes = notificacaoRepository.findByUsuarioIdOrderByCriadaEmDesc(
                usuario.getId(), Pageable.unpaged());
        long atualizadas = 0;
        for (Notificacao notificacao : notificacoes) {
            if (!notificacao.isLida()) {
                notificacao.setLida(true);
                notificacaoRepository.save(notificacao);
                atualizadas++;
            }
        }
        return atualizadas;
    }

    @Transactional
    public NotificacaoResponse reenviar(UUID id) {
        Usuario usuario = usuarioAutenticadoService.get();
        Notificacao notificacao = buscarDoUsuario(id, usuario);
        LocalDateTime agora = LocalDateTime.now();
        notificacao.setStatusEntrega(StatusEntregaNotificacao.ENTREGUE);
        notificacao.setErroEntrega(null);
        notificacao.setTentativas(notificacao.getTentativas() + 1);
        notificacao.setUltimaTentativaEm(agora);
        notificacao.setEntregueEm(agora);
        return mapear(notificacaoRepository.save(notificacao));
    }

    @Transactional
    public NotificacaoResponse notificar(
            Usuario usuario,
            TipoNotificacao tipo,
            String chaveEvento,
            String titulo,
            String mensagem,
            String contexto) {
        return notificacaoRepository.findByUsuarioIdAndChaveEvento(usuario.getId(), chaveEvento)
                .map(this::mapear)
                .orElseGet(() -> entregar(
                        usuario, tipo, chaveEvento, titulo, mensagem, contexto));
    }

    @Transactional
    public NotificacaoResponse registrarFalha(
            Usuario usuario,
            TipoNotificacao tipo,
            String chaveEvento,
            String titulo,
            String mensagem,
            String contexto,
            String erro) {
        Notificacao notificacao = notificacaoRepository
                .findByUsuarioIdAndChaveEvento(usuario.getId(), chaveEvento)
                .orElseGet(() -> novaNotificacao(usuario, tipo, chaveEvento, titulo, mensagem, contexto));
        notificacao.setStatusEntrega(StatusEntregaNotificacao.FALHA);
        notificacao.setErroEntrega(limitar(erro, 500));
        notificacao.setTentativas(notificacao.getTentativas() + 1);
        notificacao.setUltimaTentativaEm(LocalDateTime.now());
        return mapear(notificacaoRepository.save(notificacao));
    }

    public void notificarContratacao(Usuario usuario, Investimento investimento, BigDecimal valor) {
        String produto = investimento.getProdutoFinanceiro().getNome();
        notificar(
                usuario,
                TipoNotificacao.CONTRATACAO,
                "CONTRATACAO:" + investimento.getId(),
                "Contratação confirmada",
                "Sua contratação de " + produto + " foi confirmada.",
                "investimentoId=" + investimento.getId() + "; valor=" + valor);
    }

    public void notificarResgate(Usuario usuario, Investimento investimento, BigDecimal valorLiquido) {
        notificar(
                usuario,
                TipoNotificacao.RESGATE,
                "RESGATE:" + investimento.getId() + ":" + investimento.getUpdatedAt(),
                "Resgate concluído",
                "O resgate do investimento " + investimento.getProdutoFinanceiro().getNome() + " foi concluído.",
                "investimentoId=" + investimento.getId() + "; valorLiquido=" + valorLiquido);
    }

    public void notificarValorizacao(Usuario usuario, Investimento investimento, BigDecimal valorAtual) {
        notificar(
                usuario,
                TipoNotificacao.VALORIZACAO,
                "VALORIZACAO:" + investimento.getId() + ":" + LocalDate.now(),
                "Investimento valorizado",
                "O valor projetado do investimento " + investimento.getProdutoFinanceiro().getNome()
                        + " foi atualizado na sua carteira.",
                "investimentoId=" + investimento.getId() + "; valorAtual=" + valorAtual);
    }

    public void notificarVencimento(Usuario usuario, Investimento investimento) {
        if (investimento == null || investimento.getDataVencimento() == null) {
            return;
        }
        notificar(
                usuario,
                TipoNotificacao.VENCIMENTO,
                "VENCIMENTO:" + investimento.getId() + ":" + investimento.getDataVencimento(),
                "Investimento vencido",
                "O investimento " + investimento.getProdutoFinanceiro().getNome() + " atingiu o vencimento.",
                "investimentoId=" + investimento.getId() + "; dataVencimento=" + investimento.getDataVencimento());
    }

    public void notificarFalhaOperacao(Usuario usuario, String operacao, String chaveTentativa, String contexto) {
        notificar(
                usuario,
                TipoNotificacao.FALHA,
                "FALHA:" + operacao + ":" + chaveTentativa,
                "Não foi possível concluir a operação",
                "A operação de " + operacao.toLowerCase() + " não foi concluída. Verifique os dados e tente novamente.",
                contexto);
    }

    public void notificarBloqueio(Usuario usuario, Investimento investimento, UUID bloqueioId) {
        notificar(
                usuario,
                TipoNotificacao.BLOQUEIO,
                "BLOQUEIO:" + bloqueioId + ":CRIADO",
                "Bloqueio judicial registrado",
                "Um bloqueio judicial foi registrado em um investimento da sua carteira.",
                "investimentoId=" + investimento.getId() + "; bloqueioId=" + bloqueioId);
    }

    public void notificarBloqueioAtualizado(Usuario usuario, Investimento investimento, UUID bloqueioId) {
        notificar(
                usuario,
                TipoNotificacao.BLOQUEIO,
                "BLOQUEIO:" + bloqueioId + ":ATUALIZADO:" + LocalDateTime.now(),
                "Bloqueio judicial atualizado",
                "Os dados de um bloqueio judicial da sua carteira foram atualizados.",
                "investimentoId=" + investimento.getId() + "; bloqueioId=" + bloqueioId);
    }

    public void notificarDesbloqueio(Usuario usuario, Investimento investimento, UUID bloqueioId) {
        notificar(
                usuario,
                TipoNotificacao.DESBLOQUEIO,
                "BLOQUEIO:" + bloqueioId + ":DESBLOQUEADO",
                "Investimento desbloqueado",
                "Um bloqueio judicial foi encerrado e a situação do investimento foi atualizada.",
                "investimentoId=" + investimento.getId() + "; bloqueioId=" + bloqueioId);
    }

    private NotificacaoResponse entregar(
            Usuario usuario,
            TipoNotificacao tipo,
            String chaveEvento,
            String titulo,
            String mensagem,
            String contexto) {
        Notificacao notificacao = novaNotificacao(usuario, tipo, chaveEvento, titulo, mensagem, contexto);
        LocalDateTime agora = LocalDateTime.now();
        notificacao.setStatusEntrega(StatusEntregaNotificacao.ENTREGUE);
        notificacao.setTentativas(1);
        notificacao.setUltimaTentativaEm(agora);
        notificacao.setEntregueEm(agora);
        return mapear(notificacaoRepository.save(notificacao));
    }

    private Notificacao novaNotificacao(
            Usuario usuario,
            TipoNotificacao tipo,
            String chaveEvento,
            String titulo,
            String mensagem,
            String contexto) {
        Notificacao notificacao = new Notificacao();
        notificacao.setUsuario(usuario);
        notificacao.setTipo(tipo);
        notificacao.setChaveEvento(limitar(chaveEvento, 180));
        notificacao.setTitulo(limitar(titulo, 140));
        notificacao.setMensagem(limitar(mensagem, 500));
        notificacao.setContexto(contexto);
        notificacao.setStatusEntrega(StatusEntregaNotificacao.PENDENTE);
        notificacao.setLida(false);
        notificacao.setTentativas(0);
        notificacao.setCriadaEm(LocalDateTime.now());
        return notificacao;
    }

    private void criarNotificacoesDeVencimento(Usuario usuario) {
        LocalDate hoje = LocalDate.now();
        investimentoRepository.findByUsuarioIdAndStatus(usuario.getId(), StatusInvestimento.ATIVO)
                .stream()
                .filter(investimento -> investimento.getDataVencimento() != null)
                .filter(investimento -> !investimento.getDataVencimento().isAfter(hoje))
                .forEach(investimento -> notificarVencimento(usuario, investimento));
    }

    private Notificacao buscarDoUsuario(UUID id, Usuario usuario) {
        return notificacaoRepository.findByIdAndUsuarioId(id, usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Notificação não encontrada."));
    }

    private NotificacaoResponse mapear(Notificacao notificacao) {
        return NotificacaoResponse.builder()
                .id(notificacao.getId())
                .tipo(notificacao.getTipo())
                .chaveEvento(notificacao.getChaveEvento())
                .titulo(notificacao.getTitulo())
                .mensagem(notificacao.getMensagem())
                .contexto(notificacao.getContexto())
                .statusEntrega(notificacao.getStatusEntrega())
                .lida(notificacao.isLida())
                .tentativas(notificacao.getTentativas())
                .erroEntrega(notificacao.getErroEntrega())
                .criadaEm(notificacao.getCriadaEm())
                .entregueEm(notificacao.getEntregueEm())
                .ultimaTentativaEm(notificacao.getUltimaTentativaEm())
                .build();
    }

    private String limitar(String valor, int tamanho) {
        if (valor == null) return null;
        return valor.length() <= tamanho ? valor : valor.substring(0, tamanho);
    }
}
