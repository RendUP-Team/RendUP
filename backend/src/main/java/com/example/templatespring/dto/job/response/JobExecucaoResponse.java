package com.example.templatespring.dto.job.response;

import com.example.templatespring.entity.enums.StatusJobFinanceiro;
import com.example.templatespring.entity.enums.TipoJobFinanceiro;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class JobExecucaoResponse {

    private UUID id;
    private TipoJobFinanceiro tipo;
    private StatusJobFinanceiro status;
    private LocalDateTime iniciadoEm;
    private LocalDateTime finalizadoEm;
    private Long duracaoMs;
    private int itensProcessados;
    private int itensComFalha;
    private String falhas;
    private String mensagem;
    private UUID usuarioExecutorId;
    private String usuarioExecutorNome;
    private UUID reprocessamentoDeId;
}
