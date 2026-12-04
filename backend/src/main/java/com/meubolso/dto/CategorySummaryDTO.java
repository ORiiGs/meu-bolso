package com.meubolso.dto;

import java.math.BigDecimal;

public record CategorySummaryDTO(
        Long categoryId,
        String name,
        String color,
        BigDecimal total,
        BigDecimal monthlyLimit,
        boolean overLimit
) {
}
