package com.meubolso.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.meubolso.enums.TransactionType;

public record TransactionResponseDTO(
        Long id,
        String description,
        BigDecimal amount,
        TransactionType type,
        LocalDate date,
        Long categoryId,
        String categoryName,
        String categoryColor
) {
}
