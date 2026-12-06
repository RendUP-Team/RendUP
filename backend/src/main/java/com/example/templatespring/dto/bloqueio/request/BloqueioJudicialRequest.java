package com.example.templatespring.dto.bloqueio.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class BloqueioJudicialRequest {

    @NotBlank(message = "O número do processo é obrigatório.")
    @Size(max = 80, message = "O número do processo deve possuir no máximo 80 caracteres.")
    private String numeroProcesso;

    @NotBlank(message = "O órgão emissor é obrigatório.")
    @Size(max = 120, message = "O órgão emissor deve possuir no máximo 120 caracteres.")
    private String orgaoEmissor;

    @NotBlank(message = "O motivo é obrigatório.")
    @Size(max = 500, message = "O motivo deve possuir no máximo 500 caracteres.")
    private String motivo;

    @NotNull(message = "O valor bloqueado é obrigatório.")
    @DecimalMin(value = "0.01", message = "O valor bloqueado deve ser maior que zero.")
    @Digits(integer = 17, fraction = 2, message = "O valor bloqueado deve possuir no máximo duas casas decimais.")
    private BigDecimal valorBloqueado;

    @Size(max = 500, message = "A observação deve possuir no máximo 500 caracteres.")
    private String observacao;
}
