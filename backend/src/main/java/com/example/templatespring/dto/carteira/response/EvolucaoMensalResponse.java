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
public class EvolucaoMensalResponse {

    private String mes;
    private BigDecimal saldoTotal;
}
