package com.expensetracker.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record BudgetRequest(
        @NotNull Long categoryId,
        @Min(1) @Max(12) int month,
        @Min(2000) @Max(2100) int year,
        @NotNull @DecimalMin("0.01") BigDecimal limitAmount) {}
