package com.example.templatespring.service;

import com.example.templatespring.dto.reconciliacao.response.ReconciliacaoDivergenciaResponse;
import com.example.templatespring.dto.reconciliacao.response.ReconciliacaoResponse;
import com.example.templatespring.entity.Investimento;
import com.example.templatespring.entity.MovimentacaoSaldo;
import com.example.templatespring.entity.ReconciliacaoDivergencia;
import com.example.templatespring.entity.ReconciliacaoExecucao;
import com.example.templatespring.entity.enums.StatusInvestimento;
import com.example.templatespring.entity.enums.StatusReconciliacao;
import com.example.templatespring.entity.enums.TipoMovimentacaoSaldo;
import com.example.templatespring.entity.security.Usuario;
import com.example.templatespring.exception.RecursoNaoEncontradoException;
import com.example.templatespring.repository.InvestimentoRepository;
import com.example.templatespring.repository.MovimentacaoSaldoRepository;
import com.example.templatespring.repository.ReconciliacaoExecucaoRepository;
import com.example.templatespring.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReconciliacaoService {

    private static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    private static final BigDecimal TOLERANCIA = new BigDecimal("0.01");

    private final UsuarioAutenticadoService usuarioAutenticadoService;
    private final UsuarioRepository usuarioRepository;
    private final InvestimentoRepository investimentoRepository;
    private final MovimentacaoSaldoRepository movimentacaoRepository;
    private final ReconciliacaoExecucaoRepository execucaoRepository;

    public ReconciliacaoService(
            UsuarioAutenticadoService usuarioAutenticadoService,
            UsuarioRepository usuarioRepository,
            InvestimentoRepository investimentoRepository,
            MovimentacaoSaldoRepository movimentacaoRepository,
            ReconciliacaoExecucaoRepository execucaoRepository) {
        this.usuarioAutenticadoService = usuarioAutenticadoService;
        this.usuarioRepository = usuarioRepository;
        this.investimentoRepository = investimentoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.execucaoRepository = execucaoRepository;
    }

    @Transactional
    public ReconciliacaoResponse executar() {
        Usuario executor = usuarioAutenticadoService.get();
        List<Usuario> usuarios = usuarioRepository.findAll();
        List<Investimento> investimentos = investimentoRepository.findAll();
        List<MovimentacaoSaldo> movimentacoes = movimentacaoRepository.findAll(
                Sort.by(Sort.Direction.ASC, "dataMovimentacao"));

        ReconciliacaoExecucao execucao = new ReconciliacaoExecucao();
        execucao.setUsuarioExecutor(executor);
        execucao.setExecutadaEm(java.time.LocalDateTime.now());
        execucao.setUsuariosConferidos(usuarios.size());
        execucao.setInvestimentosConferidos(investimentos.size());
        execucao.setMovimentacoesConferidas(movimentacoes.size());

        Map<UUID, List<MovimentacaoSaldo>> movimentacoesPorUsuario = agruparPorUsuario(movimentacoes);
        Map<UUID, List<MovimentacaoSaldo>> movimentacoesPorInvestimento = agruparPorInvestimento(movimentacoes);
        Map<UUID, Investimento> investimentosPorId = new HashMap<>();
        investimentos.forEach(investimento -> investimentosPorId.put(investimento.getId(), investimento));

        BigDecimal saldoRegistrado = somarUsuarios(usuarios);
        BigDecimal saldoDerivado = somarMovimentacoes(movimentacoes);
        BigDecimal investimentosRegistrados = somarInvestimentos(investimentos);
        BigDecimal contratacoesDerivadas = somarPorTipo(movimentacoes, TipoMovimentacaoSaldo.CONTRATACAO)
                .abs()
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal resgatesDerivados = somarPorTipo(movimentacoes, TipoMovimentacaoSaldo.RESGATE);

        execucao.setSaldoRegistrado(saldoRegistrado);
        execucao.setSaldoDerivado(saldoDerivado);
        execucao.setInvestimentosRegistrados(investimentosRegistrados);
        execucao.setContratacoesDerivadas(contratacoesDerivadas);
        execucao.setResgatesDerivados(resgatesDerivados);

        if (diferente(saldoDerivado, saldoRegistrado)) {
            adicionarDivergencia(
                    execucao,
                    "SALDO_GLOBAL",
                    null,
                    null,
                    null,
                    "saldoDisponivel",
                    saldoDerivado,
                    saldoRegistrado,
                    "A soma das movimentações não corresponde ao saldo disponível registrado dos usuários.");
        }

        for (Usuario usuario : usuarios) {
            conferirSaldoDoUsuario(execucao, usuario, movimentacoesPorUsuario.getOrDefault(usuario.getId(), List.of()));
        }

        for (MovimentacaoSaldo movimentacao : movimentacoes) {
            if (movimentacao.getInvestimento() == null) {
                continue;
            }
            UUID investimentoId = movimentacao.getInvestimento().getId();
            Investimento investimento = investimentosPorId.get(investimentoId);
            if (investimento == null) {
                adicionarDivergencia(
                        execucao,
                        "MOVIMENTACAO_ORFA",
                        movimentacao.getId(),
                        movimentacao.getUsuario() == null ? null : movimentacao.getUsuario().getId(),
                        investimentoId,
                        "investimento",
                        null,
                        null,
                        "A movimentação referencia um investimento que não foi encontrado.");
            } else if (movimentacao.getUsuario() != null
                    && investimento.getUsuario() != null
                    && !movimentacao.getUsuario().getId().equals(investimento.getUsuario().getId())) {
                adicionarDivergencia(
                        execucao,
                        "MOVIMENTACAO_PROPRIETARIO",
                        movimentacao.getId(),
                        movimentacao.getUsuario().getId(),
                        investimentoId,
                        "usuario",
                        null,
                        null,
                        "A movimentação e o investimento pertencem a usuários diferentes.");
            }
        }

        for (Investimento investimento : investimentos) {
            conferirInvestimento(
                    execucao,
                    investimento,
                    movimentacoesPorInvestimento.getOrDefault(investimento.getId(), List.of()));
        }

        execucao.setQuantidadeDivergencias(execucao.getDivergencias().size());
        execucao.setStatus(execucao.getDivergencias().isEmpty()
                ? StatusReconciliacao.CONSISTENTE
                : StatusReconciliacao.DIVERGENCIA);
        execucao.setMensagem(execucao.getDivergencias().isEmpty()
                ? "Reconciliação concluída sem divergências."
                : "Reconciliação concluída com divergências. Nenhuma correção automática foi aplicada.");

        return mapear(execucaoRepository.save(execucao));
    }

    @Transactional(readOnly = true)
    public Page<ReconciliacaoResponse> listar(Pageable pageable) {
        usuarioAutenticadoService.get();
        return execucaoRepository.findAllByOrderByExecutadaEmDesc(pageable).map(this::mapear);
    }

    @Transactional(readOnly = true)
    public ReconciliacaoResponse buscar(UUID id) {
        usuarioAutenticadoService.get();
        return execucaoRepository.findById(id)
                .map(this::mapear)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Execução de reconciliação não encontrada."));
    }

    private void conferirSaldoDoUsuario(
            ReconciliacaoExecucao execucao,
            Usuario usuario,
            List<MovimentacaoSaldo> movimentacoes) {
        BigDecimal saldoCorrente = ZERO;
        for (MovimentacaoSaldo movimentacao : movimentacoes) {
            BigDecimal saldoAntesEsperado = saldoCorrente;
            BigDecimal saldoAntesRegistrado = dinheiro(movimentacao.getSaldoAntes());
            if (diferente(saldoAntesEsperado, saldoAntesRegistrado)) {
                adicionarDivergencia(
                        execucao,
                        "MOVIMENTACAO_SALDO",
                        movimentacao.getId(),
                        usuario.getId(),
                        movimentacao.getInvestimento() == null ? null : movimentacao.getInvestimento().getId(),
                        "saldoAntes",
                        saldoAntesEsperado,
                        saldoAntesRegistrado,
                        "O saldo anterior da movimentação não corresponde ao saldo derivado da movimentação anterior.");
            }

            BigDecimal valor = dinheiro(movimentacao.getValor());
            BigDecimal saldoAposEsperado = saldoAntesEsperado.add(valor).setScale(2, RoundingMode.HALF_UP);
            BigDecimal saldoAposRegistrado = dinheiro(movimentacao.getSaldoApos());
            if (diferente(saldoAposEsperado, saldoAposRegistrado)) {
                adicionarDivergencia(
                        execucao,
                        "MOVIMENTACAO_SALDO",
                        movimentacao.getId(),
                        usuario.getId(),
                        movimentacao.getInvestimento() == null ? null : movimentacao.getInvestimento().getId(),
                        "saldoApos",
                        saldoAposEsperado,
                        saldoAposRegistrado,
                        "O saldo posterior da movimentação não corresponde ao valor movimentado.");
            }
            saldoCorrente = saldoAposEsperado;
        }

        BigDecimal saldoRegistrado = dinheiro(usuario.getSaldoDisponivel());
        if (diferente(saldoCorrente, saldoRegistrado)) {
            adicionarDivergencia(
                    execucao,
                    "SALDO_USUARIO",
                    usuario.getId(),
                    usuario.getId(),
                    null,
                    "saldoDisponivel",
                    saldoCorrente,
                    saldoRegistrado,
                    "O saldo derivado das movimentações do usuário não corresponde ao saldo registrado.");
        }
    }

    private void conferirInvestimento(
            ReconciliacaoExecucao execucao,
            Investimento investimento,
            List<MovimentacaoSaldo> movimentacoes) {
        long contratacoes = movimentacoes.stream()
                .filter(movimentacao -> movimentacao.getTipo() == TipoMovimentacaoSaldo.CONTRATACAO)
                .count();
        if (contratacoes == 0) {
            adicionarDivergencia(
                    execucao,
                    "INVESTIMENTO_SEM_CONTRATACAO",
                    investimento.getId(),
                    investimento.getUsuario() == null ? null : investimento.getUsuario().getId(),
                    investimento.getId(),
                    "movimentacoes",
                    BigDecimal.ONE,
                    BigDecimal.ZERO,
                    "O investimento não possui movimentação de contratação associada.");
        }

        if (dinheiro(investimento.getValorAtual()).compareTo(ZERO) < 0
                || dinheiro(investimento.getValorAplicado()).compareTo(ZERO) < 0) {
            adicionarDivergencia(
                    execucao,
                    "INVESTIMENTO_VALOR_INVALIDO",
                    investimento.getId(),
                    investimento.getUsuario() == null ? null : investimento.getUsuario().getId(),
                    investimento.getId(),
                    "valor",
                    ZERO,
                    dinheiro(investimento.getValorAtual()),
                    "O investimento possui valor atual ou aplicado negativo.");
        }

        if (investimento.getStatus() == StatusInvestimento.RESGATADO
                && dinheiro(investimento.getValorAtual()).compareTo(ZERO) != 0) {
            adicionarDivergencia(
                    execucao,
                    "INVESTIMENTO_STATUS",
                    investimento.getId(),
                    investimento.getUsuario() == null ? null : investimento.getUsuario().getId(),
                    investimento.getId(),
                    "valorAtual",
                    ZERO,
                    dinheiro(investimento.getValorAtual()),
                    "Um investimento resgatado deveria possuir valor atual igual a zero.");
        }

        BigDecimal contratado = movimentacoes.stream()
                .filter(movimentacao -> movimentacao.getTipo() == TipoMovimentacaoSaldo.CONTRATACAO)
                .map(movimentacao -> dinheiro(movimentacao.getValor()).abs())
                .reduce(ZERO, BigDecimal::add);
        if (investimento.getStatus() == StatusInvestimento.ATIVO
                && dinheiro(investimento.getValorAplicado()).compareTo(contratado.add(TOLERANCIA)) > 0) {
            adicionarDivergencia(
                    execucao,
                    "INVESTIMENTO_APLICADO",
                    investimento.getId(),
                    investimento.getUsuario() == null ? null : investimento.getUsuario().getId(),
                    investimento.getId(),
                    "valorAplicado",
                    contratado,
                    dinheiro(investimento.getValorAplicado()),
                    "O valor aplicado registrado é maior que o total contratado nas movimentações.");
        }
    }

    private Map<UUID, List<MovimentacaoSaldo>> agruparPorUsuario(List<MovimentacaoSaldo> movimentacoes) {
        Map<UUID, List<MovimentacaoSaldo>> agrupadas = new HashMap<>();
        for (MovimentacaoSaldo movimentacao : movimentacoes) {
            if (movimentacao.getUsuario() != null) {
                agrupadas.computeIfAbsent(movimentacao.getUsuario().getId(), chave -> new ArrayList<>())
                        .add(movimentacao);
            }
        }
        return agrupadas;
    }

    private Map<UUID, List<MovimentacaoSaldo>> agruparPorInvestimento(List<MovimentacaoSaldo> movimentacoes) {
        Map<UUID, List<MovimentacaoSaldo>> agrupadas = new HashMap<>();
        for (MovimentacaoSaldo movimentacao : movimentacoes) {
            if (movimentacao.getInvestimento() != null) {
                agrupadas.computeIfAbsent(movimentacao.getInvestimento().getId(), chave -> new ArrayList<>())
                        .add(movimentacao);
            }
        }
        return agrupadas;
    }

    private BigDecimal somarUsuarios(List<Usuario> usuarios) {
        return usuarios.stream()
                .map(usuario -> dinheiro(usuario.getSaldoDisponivel()))
                .reduce(ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal somarInvestimentos(List<Investimento> investimentos) {
        return investimentos.stream()
                .map(investimento -> dinheiro(investimento.getValorAtual()))
                .reduce(ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal somarMovimentacoes(List<MovimentacaoSaldo> movimentacoes) {
        return movimentacoes.stream()
                .map(movimentacao -> dinheiro(movimentacao.getValor()))
                .reduce(ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal somarPorTipo(List<MovimentacaoSaldo> movimentacoes, TipoMovimentacaoSaldo tipo) {
        return movimentacoes.stream()
                .filter(movimentacao -> movimentacao.getTipo() == tipo)
                .map(movimentacao -> dinheiro(movimentacao.getValor()))
                .reduce(ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private void adicionarDivergencia(
            ReconciliacaoExecucao execucao,
            String tipo,
            UUID referenciaId,
            UUID usuarioId,
            UUID investimentoId,
            String campo,
            BigDecimal esperado,
            BigDecimal registrado,
            String descricao) {
        ReconciliacaoDivergencia divergencia = new ReconciliacaoDivergencia();
        divergencia.setTipo(tipo);
        divergencia.setReferenciaId(referenciaId);
        divergencia.setUsuarioId(usuarioId);
        divergencia.setInvestimentoId(investimentoId);
        divergencia.setCampo(campo);
        divergencia.setValorEsperado(esperado == null ? null : dinheiro(esperado));
        divergencia.setValorRegistrado(registrado == null ? null : dinheiro(registrado));
        divergencia.setDiferenca(esperado == null || registrado == null
                ? null
                : dinheiro(registrado.subtract(esperado)));
        divergencia.setDescricao(descricao);
        execucao.adicionarDivergencia(divergencia);
    }

    private boolean diferente(BigDecimal esperado, BigDecimal registrado) {
        return dinheiro(esperado).subtract(dinheiro(registrado)).abs().compareTo(TOLERANCIA) > 0;
    }

    private BigDecimal dinheiro(BigDecimal valor) {
        return valor == null ? ZERO : valor.setScale(2, RoundingMode.HALF_UP);
    }

    private ReconciliacaoResponse mapear(ReconciliacaoExecucao execucao) {
        List<ReconciliacaoDivergenciaResponse> divergencias = execucao.getDivergencias().stream()
                .map(divergencia -> ReconciliacaoDivergenciaResponse.builder()
                        .id(divergencia.getId())
                        .tipo(divergencia.getTipo())
                        .referenciaId(divergencia.getReferenciaId())
                        .usuarioId(divergencia.getUsuarioId())
                        .investimentoId(divergencia.getInvestimentoId())
                        .campo(divergencia.getCampo())
                        .valorEsperado(divergencia.getValorEsperado())
                        .valorRegistrado(divergencia.getValorRegistrado())
                        .diferenca(divergencia.getDiferenca())
                        .descricao(divergencia.getDescricao())
                        .build())
                .toList();
        Usuario executor = execucao.getUsuarioExecutor();
        return ReconciliacaoResponse.builder()
                .id(execucao.getId())
                .status(execucao.getStatus())
                .executadaEm(execucao.getExecutadaEm())
                .usuarioExecutorId(executor.getId())
                .usuarioExecutorNome(executor.getNome())
                .usuariosConferidos(execucao.getUsuariosConferidos())
                .investimentosConferidos(execucao.getInvestimentosConferidos())
                .movimentacoesConferidas(execucao.getMovimentacoesConferidas())
                .saldoRegistrado(execucao.getSaldoRegistrado())
                .saldoDerivado(execucao.getSaldoDerivado())
                .investimentosRegistrados(execucao.getInvestimentosRegistrados())
                .contratacoesDerivadas(execucao.getContratacoesDerivadas())
                .resgatesDerivados(execucao.getResgatesDerivados())
                .quantidadeDivergencias(execucao.getQuantidadeDivergencias())
                .mensagem(execucao.getMensagem())
                .divergencias(divergencias)
                .build();
    }
}
