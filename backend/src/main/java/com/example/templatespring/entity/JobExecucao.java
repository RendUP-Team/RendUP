package com.example.templatespring.entity;

import com.example.templatespring.entity.enums.StatusJobFinanceiro;
import com.example.templatespring.entity.enums.TipoJobFinanceiro;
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
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "job_execucao")
@Getter
@Setter
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class JobExecucao {

    @Id
    @GeneratedValue
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoJobFinanceiro tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusJobFinanceiro status;

    @Column(name = "iniciado_em", nullable = false)
    private LocalDateTime iniciadoEm;

    @Column(name = "finalizado_em")
    private LocalDateTime finalizadoEm;

    @Column(name = "itens_processados", nullable = false)
    private int itensProcessados;

    @Column(name = "itens_com_falha", nullable = false)
    private int itensComFalha;

    @Column(columnDefinition = "text")
    private String falhas;

    @Column(nullable = false, length = 500)
    private String mensagem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_executor_id", nullable = false)
    private Usuario usuarioExecutor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reprocessamento_de_id")
    private JobExecucao reprocessamentoDe;
}
