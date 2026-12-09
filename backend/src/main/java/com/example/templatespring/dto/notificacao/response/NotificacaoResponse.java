package com.example.templatespring.dto.notificacao.response;

import com.example.templatespring.entity.enums.StatusEntregaNotificacao;
import com.example.templatespring.entity.enums.TipoNotificacao;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class NotificacaoResponse {

    private UUID id;
    private TipoNotificacao tipo;
    private String chaveEvento;
    private String titulo;
    private String mensagem;
    private String contexto;
    private StatusEntregaNotificacao statusEntrega;
    private boolean lida;
    private int tentativas;
    private String erroEntrega;
    private LocalDateTime criadaEm;
    private LocalDateTime entregueEm;
    private LocalDateTime ultimaTentativaEm;
}
