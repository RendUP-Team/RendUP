package com.example.templatespring.dto.bloqueio.response;

import com.example.templatespring.entity.enums.AcaoBloqueioJudicial;
import java.math.BigDecimal;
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
public class BloqueioHistoricoResponse {

    private UUID id;
    private UUID bloqueioId;
    private AcaoBloqueioJudicial acao;
    private UUID usuarioExecutorId;
    private String usuarioExecutorNome;
    private String numeroProcesso;
    private String orgaoEmissor;
    private String motivo;
    private BigDecimal valorBloqueado;
    private String status;
    private String observacao;
    private LocalDateTime dataEvento;
}
