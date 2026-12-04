package com.meubolso.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponseDTO(
        String month,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance,
        List<CategorySummaryDTO> expensesByCategory,
        List<TransactionResponseDTO> recentTransactions
) {
}
