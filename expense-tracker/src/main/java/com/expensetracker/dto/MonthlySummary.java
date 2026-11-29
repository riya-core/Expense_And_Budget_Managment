package com.expensetracker.dto;

import java.math.BigDecimal;

public record MonthlySummary(int month, int year,
                             BigDecimal totalIncome, BigDecimal totalExpense, BigDecimal balance) {}
