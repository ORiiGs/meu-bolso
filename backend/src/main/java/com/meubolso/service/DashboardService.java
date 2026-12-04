package com.meubolso.service;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.meubolso.dto.CategorySummaryDTO;
import com.meubolso.dto.DashboardResponseDTO;
import com.meubolso.dto.TransactionResponseDTO;
import com.meubolso.entity.AppUser;
import com.meubolso.entity.Category;
import com.meubolso.entity.Transaction;
import com.meubolso.enums.TransactionType;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final int RECENT_LIMIT = 5;

    private final TransactionService transactionService;

    @Transactional(readOnly = true)
    public DashboardResponseDTO getDashboard(String month, AppUser appUser) {
        YearMonth yearMonth = MonthParser.parse(month);
        List<Transaction> transactions = transactionService.findEntitiesByMonth(yearMonth, appUser);

        BigDecimal totalIncome = sumByType(transactions, TransactionType.INCOME);
        BigDecimal totalExpense = sumByType(transactions, TransactionType.EXPENSE);

        return new DashboardResponseDTO(
                yearMonth.toString(),
                totalIncome,
                totalExpense,
                totalIncome.subtract(totalExpense),
                summarizeExpensesByCategory(transactions),
                recentTransactions(transactions)
        );
    }

    private BigDecimal sumByType(List<Transaction> transactions, TransactionType type) {
        return transactions.stream()
                .filter(transaction -> transaction.getType() == type)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Soma os gastos (saídas) de cada categoria e marca as que passaram do limite.
    private List<CategorySummaryDTO> summarizeExpensesByCategory(List<Transaction> transactions) {
        Map<Category, BigDecimal> totals = transactions.stream()
                .filter(transaction -> transaction.getType() == TransactionType.EXPENSE)
                .collect(Collectors.groupingBy(
                        Transaction::getCategory,
                        Collectors.reducing(BigDecimal.ZERO, Transaction::getAmount, BigDecimal::add)
                ));

        return totals.entrySet().stream()
                .map(entry -> toSummary(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparing(CategorySummaryDTO::total).reversed())
                .toList();
    }

    private CategorySummaryDTO toSummary(Category category, BigDecimal total) {
        BigDecimal limit = category.getMonthlyLimit();
        boolean overLimit = limit != null && total.compareTo(limit) > 0;

        return new CategorySummaryDTO(
                category.getId(),
                category.getName(),
                category.getColor(),
                total,
                limit,
                overLimit
        );
    }

    private List<TransactionResponseDTO> recentTransactions(List<Transaction> transactions) {
        return transactions.stream()
                .sorted(TransactionService.NEWEST_FIRST)
                .limit(RECENT_LIMIT)
                .map(TransactionService::toResponseDTO)
                .toList();
    }
}
