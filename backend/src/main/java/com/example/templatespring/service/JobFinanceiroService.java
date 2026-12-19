package com.example.templatespring.service;

import com.example.templatespring.dto.produto.response.ResultadoImportacaoResponse;
import com.example.templatespring.dto.job.response.JobExecucaoResponse;
import com.example.templatespring.entity.Investimento;
import com.example.templatespring.entity.JobExecucao;
import com.example.templatespring.entity.enums.StatusInvestimento;
import com.example.templatespring.entity.enums.StatusJobFinanceiro;
import com.example.templatespring.entity.enums.TipoJobFinanceiro;
import com.example.templatespring.entity.security.Usuario;
import com.example.templatespring.exception.RecursoNaoEncontradoException;
import com.example.templatespring.repository.InvestimentoRepository;
import com.example.templatespring.repository.JobExecucaoRepository;
import com.example.templatespring.repository.UsuarioRepository;
import com.example.templatespring.service.catalogo.CatalogoSincronizacaoService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
public class JobFinanceiroService {

    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final int DIAS_ANO = 365;
    private static final String ADMIN_EMAIL = "admin@investimentos.com";

    private final UsuarioAutenticadoService usuarioAutenticadoService;
    private final JobExecucaoRepository jobRepository;
    private final InvestimentoRepository investimentoRepository;
    private final NotificacaoService notificacaoService;
    private final CatalogoSincronizacaoService catalogoSincronizacaoService;
    private final UsuarioRepository usuarioRepository;

    public JobFinanceiroService(
            UsuarioAutenticadoService usuarioAutenticadoService,
            JobExecucaoRepository jobRepository,
            InvestimentoRepository investimentoRepository,
            NotificacaoService notificacaoService,
            CatalogoSincronizacaoService catalogoSincronizacaoService,
            UsuarioRepository usuarioRepository) {
        this.usuarioAutenticadoService = usuarioAutenticadoService;
        this.jobRepository = jobRepository;
        this.investimentoRepository = investimentoRepository;
        this.notificacaoService = notificacaoService;
        this.catalogoSincronizacaoService = catalogoSincronizacaoService;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public JobExecucaoResponse executar(TipoJobFinanceiro tipo) {
        return executar(tipo, null, usuarioAutenticadoService.get());
    }

    @Transactional
    public JobExecucaoResponse executarAgendado(TipoJobFinanceiro tipo) {
        Usuario executor = usuarioRepository.findByEmail(ADMIN_EMAIL)
                .orElseThrow(() -> new IllegalStateException("Administrador do sistema não encontrado."));
        return executar(tipo, null, executor);
    }

    @Transactional
    public JobExecucaoResponse reprocessar(UUID id) {
        usuarioAutenticadoService.get();
        JobExecucao anterior = jobRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Execução de job não encontrada."));
        if (anterior.getStatus() != StatusJobFinanceiro.FALHA) {
            throw new ResponseStatusException(
                    BAD_REQUEST,
                    "Somente uma execução com falha pode ser reprocessada.");
        }
        return executar(anterior.getTipo(), anterior, usuarioAutenticadoService.get());
    }

    @Transactional(readOnly = true)
    public Page<JobExecucaoResponse> listar(Pageable pageable) {
        usuarioAutenticadoService.get();
        return jobRepository.findAllByOrderByIniciadoEmDesc(pageable).map(this::mapear);
    }

    @Transactional(readOnly = true)
    public JobExecucaoResponse buscar(UUID id) {
        usuarioAutenticadoService.get();
        return jobRepository.findById(id)
                .map(this::mapear)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Execução de job não encontrada."));
    }

    private JobExecucaoResponse executar(
            TipoJobFinanceiro tipo,
            JobExecucao reprocessamentoDe,
            Usuario executor) {
        if (tipo == null) {
            throw new ResponseStatusException(BAD_REQUEST, "O tipo do job é obrigatório.");
        }

        JobExecucao execucao = iniciar(tipo, executor, reprocessamentoDe);
        List<String> falhas = new ArrayList<>();
        int processados = 0;

        try {
            ResultadoProcessamento resultado = switch (tipo) {
                case VALORIZACAO -> processarValorizacoes(falhas);
                case VENCIMENTO -> processarVencimentos(falhas);
                case SINCRONIZACAO_CATALOGO -> processarCatalogo(falhas);
            };
            processados = resultado.processados();
            falhas.addAll(resultado.falhas());
        } catch (RuntimeException exception) {
            falhas.add("Falha geral do job: " + mensagemSegura(exception));
        }

        finalizar(execucao, processados, falhas);
        return mapear(jobRepository.save(execucao));
    }

    private JobExecucao iniciar(
            TipoJobFinanceiro tipo,
            Usuario executor,
            JobExecucao reprocessamentoDe) {
        JobExecucao execucao = new JobExecucao();
        execucao.setTipo(tipo);
        execucao.setStatus(StatusJobFinanceiro.EXECUTANDO);
        execucao.setIniciadoEm(LocalDateTime.now());
        execucao.setItensProcessados(0);
        execucao.setItensComFalha(0);
        execucao.setMensagem("Job em execução.");
        execucao.setUsuarioExecutor(executor);
        execucao.setReprocessamentoDe(reprocessamentoDe);
        return jobRepository.save(execucao);
    }

    private ResultadoProcessamento processarValorizacoes(List<String> falhas) {
        int processados = 0;
        for (Investimento investimento : investimentoRepository.findByStatus(StatusInvestimento.ATIVO)) {
            try {
                BigDecimal valorProjetado = valorProjetado(investimento);
                BigDecimal valorAtual = dinheiro(investimento.getValorAtual());
                if (valorProjetado.compareTo(valorAtual) > 0) {
                    investimento.setValorAtual(valorProjetado);
                    investimento.setUpdatedAt(LocalDateTime.now());
                    investimentoRepository.save(investimento);
                    notificacaoService.notificarValorizacao(
                            investimento.getUsuario(), investimento, valorProjetado);
                }
                processados++;
            } catch (RuntimeException exception) {
                falhas.add(falhaDoItem(investimento, exception));
            }
        }
        return new ResultadoProcessamento(processados, List.of());
    }

    private ResultadoProcessamento processarVencimentos(List<String> falhas) {
        int processados = 0;
        LocalDate hoje = LocalDate.now();
        for (Investimento investimento : investimentoRepository.findByStatus(StatusInvestimento.ATIVO)) {
            if (investimento.getDataVencimento() == null
                    || investimento.getDataVencimento().isAfter(hoje)) {
                continue;
            }
            try {
                BigDecimal valorProjetado = valorProjetado(investimento);
                if (valorProjetado.compareTo(dinheiro(investimento.getValorAtual())) > 0) {
                    investimento.setValorAtual(valorProjetado);
                    investimento.setUpdatedAt(LocalDateTime.now());
                    investimentoRepository.save(investimento);
                }
                notificacaoService.notificarVencimento(investimento.getUsuario(), investimento);
                processados++;
            } catch (RuntimeException exception) {
                falhas.add(falhaDoItem(investimento, exception));
            }
        }
        return new ResultadoProcessamento(processados, List.of());
    }

    private ResultadoProcessamento processarCatalogo(List<String> falhas) {
        ResultadoImportacaoResponse resultado = catalogoSincronizacaoService.sincronizar();
        int processados = resultado.getInseridos() + resultado.getAtualizados();
        if (!"SUCESSO".equalsIgnoreCase(resultado.getStatus())) {
            falhas.add(limitar(resultado.getMensagem(), 300));
        }
        return new ResultadoProcessamento(processados, List.of());
    }

    private void finalizar(JobExecucao execucao, int processados, List<String> falhas) {
        LocalDateTime finalizadoEm = LocalDateTime.now();
        execucao.setFinalizadoEm(finalizadoEm);
        execucao.setItensProcessados(processados);
        execucao.setItensComFalha(falhas.size());
        execucao.setFalhas(falhas.isEmpty() ? null : limitar(String.join(" | ", falhas), 4000));
        execucao.setStatus(falhas.isEmpty()
                ? StatusJobFinanceiro.CONCLUIDO
                : StatusJobFinanceiro.FALHA);
        execucao.setMensagem(falhas.isEmpty()
                ? "Job concluído com segurança e sem duplicidade."
                : "Job concluído com falhas. O reprocessamento seguro está disponível.");
    }

    private BigDecimal valorProjetado(Investimento investimento) {
        BigDecimal valorBase = dinheiro(investimento.getValorAplicado());
        BigDecimal valorAtual = dinheiro(investimento.getValorAtual());
        if (valorBase.compareTo(ZERO) <= 0 || investimento.getTaxaContratada() == null) {
            return valorAtual;
        }
        LocalDate dataAplicacao = investimento.getDataAplicacao();
        if (dataAplicacao == null) {
            return valorAtual;
        }
        long dias = Math.max(ChronoUnit.DAYS.between(dataAplicacao, LocalDate.now()), 0);
        double taxa = investimento.getTaxaContratada().doubleValue();
        if (dias == 0 || taxa <= -1) {
            return valorAtual;
        }
        double fator = Math.pow(1 + taxa, dias / (double) DIAS_ANO);
        return dinheiro(valorBase.multiply(BigDecimal.valueOf(fator)));
    }

    private String falhaDoItem(Investimento investimento, RuntimeException exception) {
        String id = investimento.getId() == null ? "sem-id" : investimento.getId().toString();
        return "Investimento " + id + ": " + mensagemSegura(exception);
    }

    private String mensagemSegura(RuntimeException exception) {
        String mensagem = exception.getMessage();
        return mensagem == null || mensagem.isBlank()
                ? exception.getClass().getSimpleName()
                : limitar(mensagem, 250);
    }

    private String limitar(String valor, int tamanho) {
        if (valor == null) return "Falha não especificada.";
        return valor.length() <= tamanho ? valor : valor.substring(0, tamanho);
    }

    private BigDecimal dinheiro(BigDecimal valor) {
        return valor == null ? ZERO : valor.setScale(2, RoundingMode.HALF_UP);
    }

    private JobExecucaoResponse mapear(JobExecucao execucao) {
        Usuario executor = execucao.getUsuarioExecutor();
        Long duracao = execucao.getFinalizadoEm() == null
                ? null
                : Duration.between(execucao.getIniciadoEm(), execucao.getFinalizadoEm()).toMillis();
        return JobExecucaoResponse.builder()
                .id(execucao.getId())
                .tipo(execucao.getTipo())
                .status(execucao.getStatus())
                .iniciadoEm(execucao.getIniciadoEm())
                .finalizadoEm(execucao.getFinalizadoEm())
                .duracaoMs(duracao)
                .itensProcessados(execucao.getItensProcessados())
                .itensComFalha(execucao.getItensComFalha())
                .falhas(execucao.getFalhas())
                .mensagem(execucao.getMensagem())
                .usuarioExecutorId(executor == null ? null : executor.getId())
                .usuarioExecutorNome(executor == null ? null : executor.getNome())
                .reprocessamentoDeId(execucao.getReprocessamentoDe() == null
                        ? null
                        : execucao.getReprocessamentoDe().getId())
                .build();
    }

    private record ResultadoProcessamento(int processados, List<String> falhas) {
    }
}
