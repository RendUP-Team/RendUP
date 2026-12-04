package com.example.templatespring.dto.investimento.response;

import com.example.templatespring.dto.movimentacao.response.MovimentacaoSaldoResponse;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class InvestimentoConsultaDetalheResponse extends InvestimentoConsultaResponse {

    private List<MovimentacaoSaldoResponse> movimentacoes;
}
