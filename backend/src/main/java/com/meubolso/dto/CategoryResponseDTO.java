package com.meubolso.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CategoryResponseDTO(
        Long id,
        String name,
        String color,
        BigDecimal monthlyLimit,
        LocalDateTime createdAt
) {
}
