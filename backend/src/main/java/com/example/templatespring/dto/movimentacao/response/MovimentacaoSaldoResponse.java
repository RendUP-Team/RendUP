package com.example.templatespring.dto.movimentacao.response;

import com.example.templatespring.entity.enums.TipoMovimentacaoSaldo;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class MovimentacaoSaldoResponse {

    private UUID id;
    private UUID investimentoId;
    private TipoMovimentacaoSaldo tipo;
    private BigDecimal valor;
    private BigDecimal saldoAntes;
    private BigDecimal saldoApos;
    private LocalDateTime dataMovimentacao;
}
