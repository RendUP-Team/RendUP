package com.example.templatespring.dto.carteira.response;

import com.example.templatespring.entity.enums.TipoProduto;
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
public class CarteiraDistribuicaoTipoResponse {

    private TipoProduto tipoProduto;
    private BigDecimal valorTotal;
    private BigDecimal percentualCarteira;
    private int quantidadeInvestimentos;
}
