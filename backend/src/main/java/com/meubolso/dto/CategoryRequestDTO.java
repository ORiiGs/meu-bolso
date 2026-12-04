package com.meubolso.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryRequestDTO {

    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 50, message = "O nome deve ter no máximo 50 caracteres")
    private String name;

    @NotBlank(message = "A cor é obrigatória")
    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "A cor deve estar no formato #RRGGBB")
    private String color;

    @Positive(message = "O limite mensal deve ser maior que zero")
    @Digits(integer = 10, fraction = 2, message = "O limite mensal deve ter no máximo 2 casas decimais")
    private BigDecimal monthlyLimit;
}
