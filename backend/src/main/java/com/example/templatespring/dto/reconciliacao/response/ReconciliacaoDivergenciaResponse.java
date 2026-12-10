package com.example.templatespring.dto.reconciliacao.response;

import java.math.BigDecimal;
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
public class ReconciliacaoDivergenciaResponse {

    private UUID id;
    private String tipo;
    private UUID referenciaId;
    private UUID usuarioId;
    private UUID investimentoId;
    private String campo;
    private BigDecimal valorEsperado;
    private BigDecimal valorRegistrado;
    private BigDecimal diferenca;
    private String descricao;
}
