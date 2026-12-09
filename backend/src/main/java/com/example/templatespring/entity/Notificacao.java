package com.example.templatespring.entity;

import com.example.templatespring.entity.enums.StatusEntregaNotificacao;
import com.example.templatespring.entity.enums.TipoNotificacao;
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
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(
        name = "notificacao",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_notificacao_usuario_evento",
                columnNames = {"usuario_id", "chave_evento"}))
@Getter
@Setter
@EqualsAndHashCode(of = "id")
@ToString(of = "id")
public class Notificacao {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoNotificacao tipo;

    @Column(name = "chave_evento", nullable = false, length = 180)
    private String chaveEvento;

    @Column(nullable = false, length = 140)
    private String titulo;

    @Column(nullable = false, length = 500)
    private String mensagem;

    @Column(columnDefinition = "text")
    private String contexto;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_entrega", nullable = false, length = 20)
    private StatusEntregaNotificacao statusEntrega;

    @Column(nullable = false)
    private boolean lida;

    @Column(nullable = false)
    private int tentativas;

    @Column(name = "erro_entrega", length = 500)
    private String erroEntrega;

    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm;

    @Column(name = "entregue_em")
    private LocalDateTime entregueEm;

    @Column(name = "ultima_tentativa_em")
    private LocalDateTime ultimaTentativaEm;
}
