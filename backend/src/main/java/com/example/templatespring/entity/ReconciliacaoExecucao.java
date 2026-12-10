package com.example.templatespring.entity;

import com.example.templatespring.entity.enums.StatusReconciliacao;
import com.example.templatespring.entity.security.Usuario;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "reconciliacao_execucao")
@Getter
@Setter
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class ReconciliacaoExecucao {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_executor_id", nullable = false)
    private Usuario usuarioExecutor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusReconciliacao status;

    @Column(name = "executada_em", nullable = false)
    private LocalDateTime executadaEm;

    @Column(name = "usuarios_conferidos", nullable = false)
    private int usuariosConferidos;

    @Column(name = "investimentos_conferidos", nullable = false)
    private int investimentosConferidos;

    @Column(name = "movimentacoes_conferidas", nullable = false)
    private int movimentacoesConferidas;

    @Column(name = "saldo_registrado", nullable = false, precision = 19, scale = 2)
    private BigDecimal saldoRegistrado;

    @Column(name = "saldo_derivado", nullable = false, precision = 19, scale = 2)
    private BigDecimal saldoDerivado;

    @Column(name = "investimentos_registrados", nullable = false, precision = 19, scale = 2)
    private BigDecimal investimentosRegistrados;

    @Column(name = "contratacoes_derivadas", nullable = false, precision = 19, scale = 2)
    private BigDecimal contratacoesDerivadas;

    @Column(name = "resgates_derivados", nullable = false, precision = 19, scale = 2)
    private BigDecimal resgatesDerivados;

    @Column(name = "quantidade_divergencias", nullable = false)
    private int quantidadeDivergencias;

    @Column(nullable = false, length = 500)
    private String mensagem;

    @OneToMany(mappedBy = "execucao", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id ASC")
    private List<ReconciliacaoDivergencia> divergencias = new ArrayList<>();

    public void adicionarDivergencia(ReconciliacaoDivergencia divergencia) {
        divergencias.add(divergencia);
        divergencia.setExecucao(this);
    }
}
