package com.example.templatespring.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "reconciliacao_divergencia")
@Getter
@Setter
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class ReconciliacaoDivergencia {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "execucao_id", nullable = false)
    private ReconciliacaoExecucao execucao;

    @Column(nullable = false, length = 40)
    private String tipo;

    @Column(name = "referencia_id")
    private UUID referenciaId;

    @Column(name = "usuario_id")
    private UUID usuarioId;

    @Column(name = "investimento_id")
    private UUID investimentoId;

    @Column(nullable = false, length = 80)
    private String campo;

    @Column(name = "valor_esperado", precision = 19, scale = 2)
    private BigDecimal valorEsperado;

    @Column(name = "valor_registrado", precision = 19, scale = 2)
    private BigDecimal valorRegistrado;

    @Column(precision = 19, scale = 2)
    private BigDecimal diferenca;

    @Column(nullable = false, length = 500)
    private String descricao;
}
