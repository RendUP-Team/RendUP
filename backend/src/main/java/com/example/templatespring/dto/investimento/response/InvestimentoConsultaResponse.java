package com.example.templatespring.dto.investimento.response;

import com.example.templatespring.entity.enums.Indexador;
import com.example.templatespring.entity.enums.StatusInvestimento;
import com.example.templatespring.entity.enums.TipoLiquidez;
import com.example.templatespring.entity.enums.TipoProduto;
import java.math.BigDecimal;
import java.time.LocalDate;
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
public class InvestimentoConsultaResponse {

    private UUID id;
    private UUID usuarioId;
    private String usuarioNome;
    private String usuarioEmail;
    private UUID produtoId;
    private String nomeProduto;
    private TipoProduto tipoProduto;
    private StatusInvestimento status;
    private BigDecimal valorAplicado;
    private BigDecimal valorAtual;
    private LocalDate dataAplicacao;
    private LocalDate dataVencimento;
    private BigDecimal rentabilidadePercentual;
    private BigDecimal taxaContratada;
    private Indexador indexador;
    private Integer carenciaDias;
    private TipoLiquidez liquidez;
    private String nivelRisco;
    private boolean bloqueado;
    private boolean falha;
    private LocalDateTime atualizadoEm;
}
