package com.expensetracker.dto;

import java.math.BigDecimal;

/** status: OK (<80%), WARNING (>=80%), EXCEEDED (>=100%). Person 3 uses it for progress-bar colours. */
public record BudgetResponse(
        Long id, Long categoryId, String categoryName,
        int month, int year,
        BigDecimal limitAmount, BigDecimal spent,
        BigDecimal percentUsed, String status) {}
