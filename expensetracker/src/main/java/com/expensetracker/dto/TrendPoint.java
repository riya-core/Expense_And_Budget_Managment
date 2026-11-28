package com.expensetracker.dto;

import java.math.BigDecimal;

/** label looks like "2026-05". Chart-ready for the line/bar charts. */
public record TrendPoint(String label, BigDecimal income, BigDecimal expense) {}
