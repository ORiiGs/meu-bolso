package com.meubolso.service;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;

import com.meubolso.exception.BadRequestException;

// Converte "2026-12" em YearMonth. Sem valor, usa o mês atual.
public final class MonthParser {

    private MonthParser() {
    }

    public static YearMonth parse(String month) {
        if (month == null || month.isBlank()) {
            return YearMonth.now();
        }

        try {
            return YearMonth.parse(month.trim());
        } catch (DateTimeParseException exception) {
            throw new BadRequestException("Mês inválido. Use o formato AAAA-MM");
        }
    }
}
