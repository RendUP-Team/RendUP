package com.example.templatespring.entity;

import com.example.templatespring.entity.enums.StatusInvestimento;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "consulta_investimento_admin")
@Getter
@Setter
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class ConsultaInvestimentoAdministrativo {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_executor_id", nullable = false)
    private Usuario usuarioExecutor;

    @Column(name = "consultada_em", nullable = false)
    private LocalDateTime consultadaEm;

    @Column(name = "filtro_usuario", length = 255)
    private String filtroUsuario;

    @Column(name = "filtro_produto", length = 255)
    private String filtroProduto;

    @Enumerated(EnumType.STRING)
    @Column(name = "filtro_status", length = 20)
    private StatusInvestimento filtroStatus;

    @Column(name = "filtro_vencimento_ate")
    private LocalDate filtroVencimentoAte;

    @Column(name = "filtro_bloqueado")
    private Boolean filtroBloqueado;

    @Column(name = "filtro_falha")
    private Boolean filtroFalha;

    @Column(name = "registros_retornados", nullable = false)
    private int registrosRetornados;
}
