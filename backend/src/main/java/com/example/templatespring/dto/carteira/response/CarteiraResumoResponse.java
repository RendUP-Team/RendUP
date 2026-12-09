package com.example.templatespring.dto.carteira.response;

import java.math.BigDecimal;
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
public class CarteiraResumoResponse {

    private BigDecimal saldoTotal;
    private BigDecimal saldoDisponivel;
    private BigDecimal totalAplicado;
    private BigDecimal totalInvestidoAtual;
    private BigDecimal totalBloqueado;
    private BigDecimal rentabilidadeTotal;
    private int quantidadeInvestimentos;
    private boolean temInvestimentoBloqueado;
}
