package com.example.templatespring.entity;

import com.example.templatespring.entity.enums.AcaoBloqueioJudicial;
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
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "bloqueio_judicial_historico")
@Getter
@Setter
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class BloqueioJudicialHistorico {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bloqueio_id", nullable = false)
    private BloqueioJudicial bloqueio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_executor_id", nullable = false)
    private Usuario usuarioExecutor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AcaoBloqueioJudicial acao;

    @Column(name = "numero_processo", nullable = false, length = 80)
    private String numeroProcesso;

    @Column(name = "orgao_emissor", nullable = false, length = 120)
    private String orgaoEmissor;

    @Column(nullable = false, length = 500)
    private String motivo;

    @Column(name = "valor_bloqueado", nullable = false, precision = 19, scale = 2)
    private BigDecimal valorBloqueado;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(length = 500)
    private String observacao;

    @Column(name = "data_evento", nullable = false)
    private LocalDateTime dataEvento;
}
