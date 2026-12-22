package com.example.templatespring.service;

import com.example.templatespring.dto.investimento.response.InvestimentoConsultaDetalheResponse;
import com.example.templatespring.dto.investimento.response.InvestimentoConsultaResponse;
import com.example.templatespring.dto.movimentacao.response.MovimentacaoSaldoResponse;
import com.example.templatespring.entity.ConsultaInvestimentoAdministrativo;
import com.example.templatespring.entity.Investimento;
import com.example.templatespring.entity.MovimentacaoSaldo;
import com.example.templatespring.entity.enums.StatusInvestimento;
import com.example.templatespring.entity.enums.TipoNotificacao;
import com.example.templatespring.entity.enums.TipoProduto;
import com.example.templatespring.entity.security.Usuario;
import com.example.templatespring.exception.RecursoNaoEncontradoException;
import com.example.templatespring.repository.ConsultaInvestimentoAdministrativoRepository;
import com.example.templatespring.repository.InvestimentoRepository;
import com.example.templatespring.repository.MovimentacaoSaldoRepository;
import com.example.templatespring.repository.NotificacaoRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InvestimentoConsultaService {

    private static final String INVESTIMENTO_NAO_ENCONTRADO = "Investimento não encontrado.";

    private final UsuarioAutenticadoService usuarioAutenticadoService;
    private final InvestimentoRepository investimentoRepository;
    private final MovimentacaoSaldoRepository movimentacaoSaldoRepository;
    private final ConsultaInvestimentoAdministrativoRepository consultaAdminRepository;
    private final NotificacaoRepository notificacaoRepository;

    public InvestimentoConsultaService(
            UsuarioAutenticadoService usuarioAutenticadoService,
            InvestimentoRepository investimentoRepository,
            MovimentacaoSaldoRepository movimentacaoSaldoRepository,
            ConsultaInvestimentoAdministrativoRepository consultaAdminRepository,
            NotificacaoRepository notificacaoRepository) {
        this.usuarioAutenticadoService = usuarioAutenticadoService;
        this.investimentoRepository = investimentoRepository;
        this.movimentacaoSaldoRepository = movimentacaoSaldoRepository;
        this.consultaAdminRepository = consultaAdminRepository;
        this.notificacaoRepository = notificacaoRepository;
    }

    @Transactional(readOnly = true)
    public Page<InvestimentoConsultaResponse> listarDoUsuario(
            StatusInvestimento status,
            TipoProduto tipoProduto,
            String nomeProduto,
            Pageable pageable) {
        Usuario usuario = usuarioAutenticadoService.get();
        String nome = nomeProduto == null || nomeProduto.isBlank() ? null : nomeProduto.trim();
        return investimentoRepository
                .buscarConsultaPorUsuario(usuario.getId(), status, tipoProduto, nome, pageable)
                .map(this::mapear);
    }

    @Transactional(readOnly = true)
    public InvestimentoConsultaDetalheResponse buscarDoUsuario(UUID investimentoId) {
        Usuario usuario = usuarioAutenticadoService.get();
        Investimento investimento = investimentoRepository
                .findByIdAndUsuarioId(investimentoId, usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(INVESTIMENTO_NAO_ENCONTRADO));

        InvestimentoConsultaDetalheResponse resposta = detalhar(investimento);
        resposta.setMovimentacoes(movimentacaoSaldoRepository
                .findByInvestimentoIdOrderByDataMovimentacaoDesc(investimentoId)
                .stream()
                .map(this::mapearMovimentacao)
                .toList());
        return resposta;
    }

    @Transactional(readOnly = true)
    public Page<MovimentacaoSaldoResponse> listarMovimentacoesDoUsuario(
            UUID investimentoId,
            Pageable pageable) {
        Usuario usuario = usuarioAutenticadoService.get();
        investimentoRepository
                .findByIdAndUsuarioId(investimentoId, usuario.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(INVESTIMENTO_NAO_ENCONTRADO));

        return movimentacaoSaldoRepository
                .findByInvestimentoIdAndUsuarioIdOrderByDataMovimentacaoDesc(
                        investimentoId, usuario.getId(), pageable)
                .map(this::mapearMovimentacao);
    }

    @Transactional
    public Page<InvestimentoConsultaResponse> listarAdministrativamente(
            StatusInvestimento status,
            TipoProduto tipoProduto,
            String nomeProduto,
            String usuarioFiltro,
            LocalDate vencimentoAte,
            Boolean bloqueado,
            Boolean falha,
            Pageable pageable) {
        String nome = nomeProduto == null || nomeProduto.isBlank() ? null : nomeProduto.trim();
        String usuario = usuarioFiltro == null || usuarioFiltro.isBlank() ? null : usuarioFiltro.trim();
        Usuario executor = usuarioAutenticadoService.get();
        Page<InvestimentoConsultaResponse> resultado = investimentoRepository
                .buscarConsultaAdministrativa(
                        status,
                        tipoProduto,
                        nome,
                        usuario,
                        vencimentoAte,
                        bloqueado,
                        falha,
                        TipoNotificacao.FALHA,
                        pageable)
                .map(this::mapearAdministrativamente);

        ConsultaInvestimentoAdministrativo consulta = new ConsultaInvestimentoAdministrativo();
        consulta.setUsuarioExecutor(executor);
        consulta.setConsultadaEm(LocalDateTime.now());
        consulta.setFiltroUsuario(usuario);
        consulta.setFiltroProduto(nome);
        consulta.setFiltroStatus(status);
        consulta.setFiltroVencimentoAte(vencimentoAte);
        consulta.setFiltroBloqueado(bloqueado);
        consulta.setFiltroFalha(falha);
        consulta.setRegistrosRetornados(resultado.getNumberOfElements());
        consultaAdminRepository.save(consulta);
        return resultado;
    }

    private InvestimentoConsultaDetalheResponse detalhar(Investimento investimento) {
        InvestimentoConsultaResponse resumo = mapear(investimento);
        InvestimentoConsultaDetalheResponse detalhe = new InvestimentoConsultaDetalheResponse();
        detalhe.setId(resumo.getId());
        detalhe.setUsuarioId(resumo.getUsuarioId());
        detalhe.setUsuarioNome(resumo.getUsuarioNome());
        detalhe.setUsuarioEmail(resumo.getUsuarioEmail());
        detalhe.setProdutoId(resumo.getProdutoId());
        detalhe.setNomeProduto(resumo.getNomeProduto());
        detalhe.setTipoProduto(resumo.getTipoProduto());
        detalhe.setStatus(resumo.getStatus());
        detalhe.setValorAplicado(resumo.getValorAplicado());
        detalhe.setValorAtual(resumo.getValorAtual());
        detalhe.setDataAplicacao(resumo.getDataAplicacao());
        detalhe.setDataVencimento(resumo.getDataVencimento());
        detalhe.setRentabilidadePercentual(resumo.getRentabilidadePercentual());
        detalhe.setTaxaContratada(resumo.getTaxaContratada());
        detalhe.setIndexador(resumo.getIndexador());
        detalhe.setCarenciaDias(resumo.getCarenciaDias());
        detalhe.setLiquidez(resumo.getLiquidez());
        detalhe.setNivelRisco(resumo.getNivelRisco());
        detalhe.setBloqueado(resumo.isBloqueado());
        detalhe.setAtualizadoEm(resumo.getAtualizadoEm());
        return detalhe;
    }

    private InvestimentoConsultaResponse mapear(Investimento investimento) {
        var produto = investimento.getProdutoFinanceiro();
        var usuario = investimento.getUsuario();
        return InvestimentoConsultaResponse.builder()
                .id(investimento.getId())
                .usuarioId(usuario.getId())
                .usuarioNome(usuario.getNome())
                .usuarioEmail(usuario.getEmail())
                .produtoId(produto.getId())
                .nomeProduto(produto.getNome())
                .tipoProduto(produto.getTipoProduto())
                .status(investimento.getStatus())
                .valorAplicado(investimento.getValorAplicado())
                .valorAtual(investimento.getValorAtual())
                .dataAplicacao(investimento.getDataAplicacao())
                .dataVencimento(investimento.getDataVencimento())
                .rentabilidadePercentual(produto.getRentabilidadePercentual())
                .taxaContratada(investimento.getTaxaContratada())
                .indexador(investimento.getIndexadorContratado())
                .carenciaDias(investimento.getCarenciaDiasContratada())
                .liquidez(produto.getLiquidez())
                .nivelRisco(produto.getNivelRisco())
                .bloqueado(investimento.isBloqueado())
                .atualizadoEm(investimento.getUpdatedAt())
                .build();
    }

    private InvestimentoConsultaResponse mapearAdministrativamente(Investimento investimento) {
        InvestimentoConsultaResponse resposta = mapear(investimento);
        resposta.setFalha(notificacaoRepository.existsByUsuarioIdAndTipoAndContextoContaining(
                investimento.getUsuario().getId(),
                TipoNotificacao.FALHA,
                "investimentoId=" + investimento.getId()));
        return resposta;
    }

    private MovimentacaoSaldoResponse mapearMovimentacao(MovimentacaoSaldo movimentacao) {
        return MovimentacaoSaldoResponse.builder()
                .id(movimentacao.getId())
                .investimentoId(movimentacao.getInvestimento() == null
                        ? null
                        : movimentacao.getInvestimento().getId())
                .tipo(movimentacao.getTipo())
                .valor(movimentacao.getValor())
                .saldoAntes(movimentacao.getSaldoAntes())
                .saldoApos(movimentacao.getSaldoApos())
                .dataMovimentacao(movimentacao.getDataMovimentacao())
                .build();
    }
}
