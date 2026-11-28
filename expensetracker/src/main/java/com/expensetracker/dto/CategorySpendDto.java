package com.expensetracker.dto;

import java.math.BigDecimal;

/** Also used as a JPQL constructor expression, so keep the (String, BigDecimal) constructor. */
public record CategorySpendDto(String category, BigDecimal total) {}
