package com.example.templatespring.entity;

import com.example.templatespring.entity.enums.StatusBloqueio;
import com.example.templatespring.entity.security.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "bloqueio_judicial")
@Getter
@Setter
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class BloqueioJudicial {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "investimento_id", nullable = false)
    private Investimento investimento;

    @Column(name = "numero_processo", nullable = false, length = 80)
    private String numeroProcesso;

    @Column(name = "orgao_emissor", nullable = false, length = 120)
    private String orgaoEmissor;

    @Column(nullable = false, length = 500)
    private String motivo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_responsavel_id", nullable = false)
    private Usuario usuarioResponsavel;

    @Column(name = "valor_bloqueado", nullable = false, precision = 19, scale = 2)
    private BigDecimal valorBloqueado;

    @Column(name = "data_bloqueio", nullable = false)
    private LocalDate dataBloqueio;

    @Column(name = "data_desbloqueio")
    private LocalDate dataDesbloqueio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusBloqueio status;

    @Column(length = 500)
    private String observacao;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
