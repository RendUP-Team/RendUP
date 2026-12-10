package com.example.templatespring.dto.reconciliacao.response;

import com.example.templatespring.entity.enums.StatusReconciliacao;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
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
public class ReconciliacaoResponse {

    private UUID id;
    private StatusReconciliacao status;
    private LocalDateTime executadaEm;
    private UUID usuarioExecutorId;
    private String usuarioExecutorNome;
    private int usuariosConferidos;
    private int investimentosConferidos;
    private int movimentacoesConferidas;
    private BigDecimal saldoRegistrado;
    private BigDecimal saldoDerivado;
    private BigDecimal investimentosRegistrados;
    private BigDecimal contratacoesDerivadas;
    private BigDecimal resgatesDerivados;
    private int quantidadeDivergencias;
    private String mensagem;
    private List<ReconciliacaoDivergenciaResponse> divergencias;
}
