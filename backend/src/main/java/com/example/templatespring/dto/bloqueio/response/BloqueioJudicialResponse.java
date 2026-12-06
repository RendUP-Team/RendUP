package com.example.templatespring.dto.bloqueio.response;

import com.example.templatespring.entity.enums.StatusBloqueio;
import java.math.BigDecimal;
import java.time.LocalDate;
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
public class BloqueioJudicialResponse {

    private UUID id;
    private UUID investimentoId;
    private String numeroProcesso;
    private String orgaoEmissor;
    private String motivo;
    private UUID usuarioResponsavelId;
    private String usuarioResponsavelNome;
    private BigDecimal valorBloqueado;
    private LocalDate dataBloqueio;
    private LocalDate dataDesbloqueio;
    private StatusBloqueio status;
    private String observacao;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<BloqueioHistoricoResponse> historico;
}
