package com.example.templatespring.dto.carteira.response;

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
public class CarteiraAlertasResponse {

    private long investimentosBloqueados;
    private int investimentosVencendoEmBreve;
    private boolean possuiAlertaBloqueio;
    private boolean possuiAlertaVencimento;
}
