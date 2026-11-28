package com.expensetracker.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Percent/status rules from TEAM_CONTRACT section 3. Single source of truth. */
public final class BudgetMath {

    private BudgetMath() {}

    /** Percentage used, 1 decimal. Returns 0 for a zero/negative limit. */
    public static BigDecimal percent(BigDecimal spent, BigDecimal limit) {
        if (limit == null || limit.signum() <= 0) return BigDecimal.ZERO;
        return spent.multiply(BigDecimal.valueOf(100)).divide(limit, 1, RoundingMode.HALF_UP);
    }

    /** OK (<80), WARNING (>=80), EXCEEDED (>=100). */
    public static String status(BigDecimal percent) {
        if (percent.compareTo(BigDecimal.valueOf(100)) >= 0) return "EXCEEDED";
        if (percent.compareTo(BigDecimal.valueOf(80)) >= 0) return "WARNING";
        return "OK";
    }
}
