package com.meubolso.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.meubolso.enums.TransactionType;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransactionRequestDTO {

    @NotBlank(message = "A descrição é obrigatória")
    @Size(max = 100, message = "A descrição deve ter no máximo 100 caracteres")
    private String description;

    @NotNull(message = "O valor é obrigatório")
    @Positive(message = "O valor deve ser maior que zero")
    @Digits(integer = 10, fraction = 2, message = "O valor deve ter no máximo 2 casas decimais")
    private BigDecimal amount;

    @NotNull(message = "Informe se é entrada ou saída")
    private TransactionType type;

    @NotNull(message = "A data é obrigatória")
    private LocalDate date;

    @NotNull(message = "A categoria é obrigatória")
    private Long categoryId;
}
