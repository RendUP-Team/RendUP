package com.example.templatespring.service;

import com.example.templatespring.dto.bloqueio.request.BloqueioJudicialRequest;
import com.example.templatespring.dto.bloqueio.response.BloqueioHistoricoResponse;
import com.example.templatespring.dto.bloqueio.response.BloqueioJudicialResponse;
import com.example.templatespring.entity.BloqueioJudicial;
import com.example.templatespring.entity.BloqueioJudicialHistorico;
import com.example.templatespring.entity.Investimento;
import com.example.templatespring.entity.enums.AcaoBloqueioJudicial;
import com.example.templatespring.entity.enums.StatusBloqueio;
import com.example.templatespring.entity.enums.StatusInvestimento;
import com.example.templatespring.entity.security.Usuario;
import com.example.templatespring.exception.RecursoNaoEncontradoException;
import com.example.templatespring.repository.BloqueioJudicialHistoricoRepository;
import com.example.templatespring.repository.BloqueioJudicialRepository;
import com.example.templatespring.repository.InvestimentoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BloqueioJudicialService {

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    private static final String INVESTIMENTO_NAO_ENCONTRADO = "Investimento não encontrado.";
    private static final String BLOQUEIO_NAO_ENCONTRADO = "Bloqueio judicial não encontrado.";

    private final BloqueioJudicialRepository bloqueioRepository;
    private final BloqueioJudicialHistoricoRepository historicoRepository;
    private final InvestimentoRepository investimentoRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;
    private final NotificacaoService notificacaoService;

    public BloqueioJudicialService(
            BloqueioJudicialRepository bloqueioRepository,
            BloqueioJudicialHistoricoRepository historicoRepository,
            InvestimentoRepository investimentoRepository,
            UsuarioAutenticadoService usuarioAutenticadoService,
            NotificacaoService notificacaoService) {
        this.bloqueioRepository = bloqueioRepository;
        this.historicoRepository = historicoRepository;
        this.investimentoRepository = investimentoRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
        this.notificacaoService = notificacaoService;
    }

    @Transactional
    public BloqueioJudicialResponse criar(UUID investimentoId, BloqueioJudicialRequest request) {
        Investimento investimento = buscarInvestimento(investimentoId);
        Usuario executor = usuarioAutenticadoService.get();
        BigDecimal valor = normalizarValor(request.getValorBloqueado());
        validarValor(investimento, valor, null);

        LocalDateTime agora = LocalDateTime.now();
        BloqueioJudicial bloqueio = new BloqueioJudicial();
        bloqueio.setInvestimento(investimento);
        preencherDados(bloqueio, request, valor);
        bloqueio.setUsuarioResponsavel(executor);
        bloqueio.setDataBloqueio(LocalDate.now());
        bloqueio.setStatus(StatusBloqueio.ATIVO);
        bloqueio.setCreatedAt(agora);
        bloqueio.setUpdatedAt(agora);

        BloqueioJudicial salvo = bloqueioRepository.save(bloqueio);
        investimento.setBloqueado(true);
        investimento.setUpdatedAt(agora);
        investimentoRepository.save(investimento);
        registrarHistorico(salvo, executor, AcaoBloqueioJudicial.CRIADO, agora);
        notificacaoService.notificarBloqueio(investimento.getUsuario(), investimento, salvo.getId());
        return mapear(salvo);
    }

    @Transactional
    public BloqueioJudicialResponse atualizar(
            UUID investimentoId,
            UUID bloqueioId,
            BloqueioJudicialRequest request) {
        Investimento investimento = buscarInvestimento(investimentoId);
        Usuario executor = usuarioAutenticadoService.get();
        BloqueioJudicial bloqueio = buscarBloqueio(investimentoId, bloqueioId);
        if (bloqueio.getStatus() != StatusBloqueio.ATIVO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível atualizar um bloqueio desbloqueado.");
        }

        BigDecimal valor = normalizarValor(request.getValorBloqueado());
        validarValor(investimento, valor, bloqueioId);
        preencherDados(bloqueio, request, valor);
        bloqueio.setUpdatedAt(LocalDateTime.now());
        BloqueioJudicial salvo = bloqueioRepository.save(bloqueio);
        registrarHistorico(salvo, executor, AcaoBloqueioJudicial.ATUALIZADO, salvo.getUpdatedAt());
        notificacaoService.notificarBloqueioAtualizado(investimento.getUsuario(), investimento, salvo.getId());
        return mapear(salvo);
    }

    @Transactional
    public BloqueioJudicialResponse desbloquear(UUID investimentoId, UUID bloqueioId) {
        Investimento investimento = buscarInvestimento(investimentoId);
        Usuario executor = usuarioAutenticadoService.get();
        BloqueioJudicial bloqueio = buscarBloqueio(investimentoId, bloqueioId);
        if (bloqueio.getStatus() == StatusBloqueio.DESBLOQUEADO) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O bloqueio judicial já está desbloqueado.");
        }

        LocalDateTime agora = LocalDateTime.now();
        bloqueio.setStatus(StatusBloqueio.DESBLOQUEADO);
        bloqueio.setDataDesbloqueio(LocalDate.now());
        bloqueio.setUpdatedAt(agora);
        BloqueioJudicial salvo = bloqueioRepository.save(bloqueio);

        boolean aindaBloqueado = bloqueioRepository.existsByInvestimentoIdAndStatus(
                investimentoId, StatusBloqueio.ATIVO);
        investimento.setBloqueado(aindaBloqueado);
        investimento.setUpdatedAt(agora);
        investimentoRepository.save(investimento);
        registrarHistorico(salvo, executor, AcaoBloqueioJudicial.DESBLOQUEADO, agora);
        notificacaoService.notificarDesbloqueio(investimento.getUsuario(), investimento, salvo.getId());
        return mapear(salvo);
    }

    @Transactional(readOnly = true)
    public List<BloqueioJudicialResponse> listarPorInvestimento(UUID investimentoId) {
        buscarInvestimento(investimentoId);
        return bloqueioRepository.findByInvestimentoIdOrderByDataBloqueioDesc(investimentoId)
                .stream()
                .map(this::mapear)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BloqueioHistoricoResponse> listarHistorico(UUID investimentoId) {
        buscarInvestimento(investimentoId);
        return historicoRepository.findByBloqueioInvestimentoIdOrderByDataEventoDesc(investimentoId)
                .stream()
                .map(this::mapearHistorico)
                .toList();
    }

    private void preencherDados(BloqueioJudicial bloqueio, BloqueioJudicialRequest request, BigDecimal valor) {
        bloqueio.setNumeroProcesso(request.getNumeroProcesso().trim());
        bloqueio.setOrgaoEmissor(request.getOrgaoEmissor().trim());
        bloqueio.setMotivo(request.getMotivo().trim());
        bloqueio.setValorBloqueado(valor);
        bloqueio.setObservacao(textoOpcional(request.getObservacao()));
    }

    private void validarValor(Investimento investimento, BigDecimal valor, UUID bloqueioAtualId) {
        if (investimento.getStatus() != StatusInvestimento.ATIVO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Só é possível bloquear um investimento ativo.");
        }
        if (valor.compareTo(ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "O valor bloqueado deve ser maior que zero.");
        }

        BigDecimal outrosBloqueios = bloqueioAtualId == null
                ? bloqueioRepository.somarAtivos(investimento.getId(), StatusBloqueio.ATIVO)
                : bloqueioRepository.somarAtivosExceto(
                        investimento.getId(), StatusBloqueio.ATIVO, bloqueioAtualId);
        BigDecimal valorAtual = normalizarValor(investimento.getValorAtual());
        if (normalizarValor(outrosBloqueios).add(valor).compareTo(valorAtual) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O total dos bloqueios não pode exceder o valor atual do investimento.");
        }
    }

    private void registrarHistorico(
            BloqueioJudicial bloqueio,
            Usuario executor,
            AcaoBloqueioJudicial acao,
            LocalDateTime dataEvento) {
        BloqueioJudicialHistorico historico = new BloqueioJudicialHistorico();
        historico.setBloqueio(bloqueio);
        historico.setUsuarioExecutor(executor);
        historico.setAcao(acao);
        historico.setNumeroProcesso(bloqueio.getNumeroProcesso());
        historico.setOrgaoEmissor(bloqueio.getOrgaoEmissor());
        historico.setMotivo(bloqueio.getMotivo());
        historico.setValorBloqueado(bloqueio.getValorBloqueado());
        historico.setStatus(bloqueio.getStatus().name());
        historico.setObservacao(bloqueio.getObservacao());
        historico.setDataEvento(dataEvento);
        historicoRepository.save(historico);
    }

    private BloqueioJudicialResponse mapear(BloqueioJudicial bloqueio) {
        Usuario responsavel = bloqueio.getUsuarioResponsavel();
        return BloqueioJudicialResponse.builder()
                .id(bloqueio.getId())
                .investimentoId(bloqueio.getInvestimento().getId())
                .numeroProcesso(bloqueio.getNumeroProcesso())
                .orgaoEmissor(bloqueio.getOrgaoEmissor())
                .motivo(bloqueio.getMotivo())
                .usuarioResponsavelId(responsavel.getId())
                .usuarioResponsavelNome(responsavel.getNome())
                .valorBloqueado(bloqueio.getValorBloqueado())
                .dataBloqueio(bloqueio.getDataBloqueio())
                .dataDesbloqueio(bloqueio.getDataDesbloqueio())
                .status(bloqueio.getStatus())
                .observacao(bloqueio.getObservacao())
                .createdAt(bloqueio.getCreatedAt())
                .updatedAt(bloqueio.getUpdatedAt())
                .historico(historicoRepository.findByBloqueioIdOrderByDataEventoDesc(bloqueio.getId())
                        .stream()
                        .map(this::mapearHistorico)
                        .toList())
                .build();
    }

    private BloqueioHistoricoResponse mapearHistorico(BloqueioJudicialHistorico historico) {
        Usuario executor = historico.getUsuarioExecutor();
        return BloqueioHistoricoResponse.builder()
                .id(historico.getId())
                .bloqueioId(historico.getBloqueio().getId())
                .acao(historico.getAcao())
                .usuarioExecutorId(executor.getId())
                .usuarioExecutorNome(executor.getNome())
                .numeroProcesso(historico.getNumeroProcesso())
                .orgaoEmissor(historico.getOrgaoEmissor())
                .motivo(historico.getMotivo())
                .valorBloqueado(historico.getValorBloqueado())
                .status(historico.getStatus())
                .observacao(historico.getObservacao())
                .dataEvento(historico.getDataEvento())
                .build();
    }

    private BloqueioJudicial buscarBloqueio(UUID investimentoId, UUID bloqueioId) {
        return bloqueioRepository.findByIdAndInvestimentoId(bloqueioId, investimentoId)
                .orElseThrow(() -> new com.example.templatespring.exception.RecursoNaoEncontradoException(
                        BLOQUEIO_NAO_ENCONTRADO));
    }

    private Investimento buscarInvestimento(UUID investimentoId) {
        return investimentoRepository.findById(investimentoId)
                .orElseThrow(() -> new com.example.templatespring.exception.RecursoNaoEncontradoException(
                        INVESTIMENTO_NAO_ENCONTRADO));
    }

    private BigDecimal normalizarValor(BigDecimal valor) {
        return valor == null ? ZERO : valor.setScale(2, RoundingMode.HALF_UP);
    }

    private String textoOpcional(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
