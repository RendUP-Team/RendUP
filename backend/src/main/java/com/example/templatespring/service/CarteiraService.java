package com.example.templatespring.service;

import com.example.templatespring.dto.carteira.response.CarteiraAlertasResponse;
import com.example.templatespring.dto.carteira.response.CarteiraDistribuicaoTipoResponse;
import com.example.templatespring.dto.carteira.response.CarteiraResumoResponse;
import com.example.templatespring.dto.carteira.response.EvolucaoMensalResponse;
import com.example.templatespring.entity.Investimento;
import com.example.templatespring.entity.MovimentacaoSaldo;
import com.example.templatespring.entity.enums.StatusBloqueio;
import com.example.templatespring.entity.enums.StatusInvestimento;
import com.example.templatespring.entity.enums.TipoProduto;
import com.example.templatespring.entity.security.Usuario;
import com.example.templatespring.repository.BloqueioJudicialRepository;
import com.example.templatespring.repository.InvestimentoRepository;
import com.example.templatespring.repository.MovimentacaoSaldoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarteiraService {

    private static final BigDecimal CEM = new BigDecimal("100");
    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final int DIAS_ANO = 365;
    private static final List<TipoProduto> ORDEM_DISTRIBUICAO = List.of(
            TipoProduto.CDB,
            TipoProduto.LCI,
            TipoProduto.LCA,
            TipoProduto.LC,
            TipoProduto.TESOURO_SELIC,
            TipoProduto.POUPANCA,
            TipoProduto.FUNDO,
            TipoProduto.ACAO);

    @Value("${carteira.alerta-vencimento.janela-dias:30}")
    private int janelaVencimentoDias = 30;

    private final UsuarioAutenticadoService usuarioAutenticadoService;
    private final InvestimentoRepository investimentoRepository;
    private final MovimentacaoSaldoRepository movimentacaoSaldoRepository;
    private final BloqueioJudicialRepository bloqueioJudicialRepository;
    private final NotificacaoService notificacaoService;

    public CarteiraService(
            UsuarioAutenticadoService usuarioAutenticadoService,
            InvestimentoRepository investimentoRepository,
            MovimentacaoSaldoRepository movimentacaoSaldoRepository,
            BloqueioJudicialRepository bloqueioJudicialRepository,
            NotificacaoService notificacaoService) {
        this.usuarioAutenticadoService = usuarioAutenticadoService;
        this.investimentoRepository = investimentoRepository;
        this.movimentacaoSaldoRepository = movimentacaoSaldoRepository;
        this.bloqueioJudicialRepository = bloqueioJudicialRepository;
        this.notificacaoService = notificacaoService;
    }

    @Transactional
    public CarteiraResumoResponse obterResumo() {
        Usuario usuario = usuarioAutenticadoService.get();
        List<Investimento> investimentos = investimentosAtivos(usuario);
        notificarValorizacoes(usuario, investimentos);
        BigDecimal saldoDisponivel = dinheiro(usuario.getSaldoDisponivel());
        BigDecimal totalAplicado = soma(investimentos.stream()
                .map(Investimento::getValorAplicado)
                .toList());
        BigDecimal totalInvestidoAtual = soma(investimentos.stream()
                .map(this::valorAtualProjetado)
                .toList());
        BigDecimal totalBloqueado = dinheiro(bloqueioJudicialRepository.somarValorBloqueadoAtivoPorUsuario(
                usuario.getId(), StatusInvestimento.ATIVO, StatusBloqueio.ATIVO));
        BigDecimal saldoTotal = saldoDisponivel.add(totalInvestidoAtual).setScale(2, RoundingMode.HALF_UP);
        BigDecimal rentabilidade = calcularRentabilidade(totalAplicado, totalInvestidoAtual);
        boolean possuiBloqueio = bloqueioJudicialRepository.contarInvestimentosBloqueadosPorUsuario(
                usuario.getId(), StatusInvestimento.ATIVO, StatusBloqueio.ATIVO) > 0;

        return CarteiraResumoResponse.builder()
                .saldoTotal(saldoTotal)
                .saldoDisponivel(saldoDisponivel)
                .totalAplicado(totalAplicado)
                .totalInvestidoAtual(totalInvestidoAtual)
                .totalBloqueado(totalBloqueado)
                .rentabilidadeTotal(rentabilidade)
                .quantidadeInvestimentos(investimentos.size())
                .temInvestimentoBloqueado(possuiBloqueio)
                .build();
    }

    @Transactional(readOnly = true)
    public List<EvolucaoMensalResponse> obterEvolucao() {
        Usuario usuario = usuarioAutenticadoService.get();
        List<MovimentacaoSaldo> movimentacoes = movimentacaoSaldoRepository
                .findByUsuarioIdOrderByDataMovimentacaoAsc(usuario.getId());
        if (movimentacoes.isEmpty()) {
            return List.of();
        }

        Map<YearMonth, BigDecimal> variacaoMensal = new TreeMap<>();
        for (MovimentacaoSaldo movimentacao : movimentacoes) {
            if (movimentacao.getDataMovimentacao() == null || movimentacao.getValor() == null) {
                continue;
            }
            YearMonth mes = YearMonth.from(movimentacao.getDataMovimentacao());
            variacaoMensal.merge(mes, dinheiro(movimentacao.getValor()), BigDecimal::add);
        }

        BigDecimal saldoAcumulado = ZERO;
        List<EvolucaoMensalResponse> evolucao = new ArrayList<>();
        for (Map.Entry<YearMonth, BigDecimal> item : variacaoMensal.entrySet()) {
            saldoAcumulado = saldoAcumulado.add(item.getValue()).setScale(2, RoundingMode.HALF_UP);
            evolucao.add(EvolucaoMensalResponse.builder()
                    .mes(item.getKey().toString())
                    .saldoTotal(saldoAcumulado.max(ZERO))
                    .build());
        }
        return evolucao;
    }

    @Transactional(readOnly = true)
    public List<CarteiraDistribuicaoTipoResponse> obterDistribuicaoPorTipo() {
        Usuario usuario = usuarioAutenticadoService.get();
        List<Investimento> investimentos = investimentosAtivos(usuario);
        Map<TipoProduto, BigDecimal> valores = new EnumMap<>(TipoProduto.class);
        Map<TipoProduto, Integer> quantidades = new EnumMap<>(TipoProduto.class);
        BigDecimal totalCarteira = ZERO;

        for (Investimento investimento : investimentos) {
            if (investimento.getProdutoFinanceiro() == null
                    || investimento.getProdutoFinanceiro().getTipoProduto() == null) {
                continue;
            }
            TipoProduto tipo = investimento.getProdutoFinanceiro().getTipoProduto();
            BigDecimal valor = valorAtualProjetado(investimento);
            valores.merge(tipo, valor, BigDecimal::add);
            quantidades.merge(tipo, 1, Integer::sum);
            totalCarteira = totalCarteira.add(valor);
        }

        BigDecimal total = dinheiro(totalCarteira);
        List<CarteiraDistribuicaoTipoResponse> resposta = new ArrayList<>();
        for (TipoProduto tipo : ORDEM_DISTRIBUICAO) {
            BigDecimal valor = dinheiro(valores.get(tipo));
            resposta.add(CarteiraDistribuicaoTipoResponse.builder()
                    .tipoProduto(tipo)
                    .valorTotal(valor)
                    .percentualCarteira(percentual(valor, total))
                    .quantidadeInvestimentos(quantidades.getOrDefault(tipo, 0))
                    .build());
        }
        return resposta;
    }

    @Transactional(readOnly = true)
    public CarteiraAlertasResponse obterAlertas() {
        Usuario usuario = usuarioAutenticadoService.get();
        List<Investimento> investimentos = investimentosAtivos(usuario);
        LocalDate hoje = LocalDate.now();
        LocalDate limite = hoje.plusDays(Math.max(janelaVencimentoDias, 1));
        int vencendo = (int) investimentos.stream()
                .filter(investimento -> investimento.getDataVencimento() != null)
                .filter(investimento -> !investimento.getDataVencimento().isBefore(hoje))
                .filter(investimento -> !investimento.getDataVencimento().isAfter(limite))
                .count();
        long bloqueados = bloqueioJudicialRepository.contarInvestimentosBloqueadosPorUsuario(
                usuario.getId(), StatusInvestimento.ATIVO, StatusBloqueio.ATIVO);

        return CarteiraAlertasResponse.builder()
                .investimentosBloqueados(bloqueados)
                .investimentosVencendoEmBreve(vencendo)
                .possuiAlertaBloqueio(bloqueados > 0)
                .possuiAlertaVencimento(vencendo > 0)
                .build();
    }

    private List<Investimento> investimentosAtivos(Usuario usuario) {
        return investimentoRepository.findByUsuarioIdAndStatus(usuario.getId(), StatusInvestimento.ATIVO);
    }

    private void notificarValorizacoes(Usuario usuario, List<Investimento> investimentos) {
        for (Investimento investimento : investimentos) {
            BigDecimal valorProjetado = valorAtualProjetado(investimento);
            if (valorProjetado.compareTo(dinheiro(investimento.getValorAtual())) > 0) {
                notificacaoService.notificarValorizacao(usuario, investimento, valorProjetado);
            }
        }
    }

    private BigDecimal valorAtualProjetado(Investimento investimento) {
        BigDecimal valorAtual = dinheiro(investimento.getValorAtual());
        if (valorAtual.compareTo(ZERO) <= 0 || investimento.getTaxaContratada() == null) {
            return valorAtual;
        }
        LocalDate referencia = investimento.getUpdatedAt() == null
                ? investimento.getDataAplicacao()
                : investimento.getUpdatedAt().toLocalDate();
        if (referencia == null) {
            return valorAtual;
        }
        long dias = Math.max(ChronoUnit.DAYS.between(referencia, LocalDate.now()), 0);
        if (dias == 0) {
            return valorAtual;
        }
        double taxa = investimento.getTaxaContratada().doubleValue();
        if (taxa <= -1) {
            return valorAtual;
        }
        double fator = Math.pow(1 + taxa, dias / (double) DIAS_ANO);
        return dinheiro(valorAtual.multiply(BigDecimal.valueOf(fator)));
    }

    private BigDecimal calcularRentabilidade(BigDecimal aplicado, BigDecimal atual) {
        if (aplicado.compareTo(ZERO) <= 0) {
            return ZERO;
        }
        return atual.subtract(aplicado)
                .multiply(CEM)
                .divide(aplicado, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal percentual(BigDecimal valor, BigDecimal total) {
        if (total.compareTo(ZERO) <= 0) {
            return ZERO;
        }
        return valor.multiply(CEM).divide(total, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal soma(List<BigDecimal> valores) {
        return dinheiro(valores.stream()
                .map(this::dinheiro)
                .reduce(ZERO, BigDecimal::add));
    }

    private BigDecimal dinheiro(BigDecimal valor) {
        return valor == null ? ZERO : valor.setScale(2, RoundingMode.HALF_UP);
    }
}
