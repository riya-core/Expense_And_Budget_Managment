package com.expensetracker.dto;

import com.expensetracker.entity.TransactionType;
import java.math.BigDecimal;

/** Raw row from the trend query (JPQL constructor expression). */
public record TrendRow(Integer year, Integer month, TransactionType type, BigDecimal total) {}
