package com.expensetracker.service;

import com.expensetracker.entity.*;
import com.expensetracker.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;

/**
 * Alert engine. Person 1's TransactionService must call check(transaction) after every save.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BudgetAlertService {

    static final BigDecimal WARN_RATIO = new BigDecimal("0.80");
    static final BigDecimal EXCEEDED_RATIO = BigDecimal.ONE;

    private final BudgetRepository budgetRepository;
    private final AlertRepository alertRepository;
    private final TransactionAnalyticsRepository analyticsRepository;
    private final NotificationService notificationService;

    /** The agreed hook with Person 1. Safe to call for any transaction. */
    @Transactional
    public void check(Transaction tx) {
        if (tx == null || tx.getType() != TransactionType.EXPENSE || tx.getCategory() == null) return;
        LocalDate d = tx.getDate();
        budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
                        tx.getUser().getId(), tx.getCategory().getId(), d.getMonthValue(), d.getYear())
                .ifPresent(this::evaluate);
    }

    /** Used by the daily scheduler: re-evaluates every budget of the current month. */
    @Transactional
    public void recheckAll() {
        YearMonth now = YearMonth.now();
        budgetRepository.findByMonthAndYear(now.getMonthValue(), now.getYear())
                .forEach(this::evaluate);
    }

    /** Computes spent/limit for one budget and creates a WARNING/EXCEEDED alert if needed. */
    @Transactional
    public void evaluate(Budget budget) {
        YearMonth ym = YearMonth.of(budget.getYear(), budget.getMonth());
        BigDecimal spent = analyticsRepository.sumByTypeAndCategory(
                budget.getUser().getId(), budget.getCategory().getId(),
                TransactionType.EXPENSE, ym.atDay(1), ym.atEndOfMonth());

        AlertType type = decide(spent, budget.getLimitAmount());
        if (type == null) return;

        // Each type is created at most once per budget (no duplicates).
        if (alertRepository.existsByBudgetIdAndType(budget.getId(), type)) return;

        String msg = (type == AlertType.EXCEEDED)
                ? String.format("You have exceeded your %s budget for %s (spent %s of %s).",
                        budget.getCategory().getName(), ym, spent, budget.getLimitAmount())
                : String.format("You have used 80%% or more of your %s budget for %s (spent %s of %s).",
                        budget.getCategory().getName(), ym, spent, budget.getLimitAmount());

        Alert alert = alertRepository.save(Alert.builder()
                .user(budget.getUser()).budget(budget).type(type).message(msg).readFlag(false).build());
        notificationService.sendAlertEmail(alert);
        log.info("Created {} alert for budget {}", type, budget.getId());
    }

    /** Pure threshold logic, easy to unit test. Returns null when no alert is needed. */
    static AlertType decide(BigDecimal spent, BigDecimal limit) {
        if (limit == null || limit.signum() <= 0) return null;
        BigDecimal ratio = spent.divide(limit, 4, RoundingMode.HALF_UP);
        if (ratio.compareTo(EXCEEDED_RATIO) >= 0) return AlertType.EXCEEDED;
        if (ratio.compareTo(WARN_RATIO) >= 0) return AlertType.WARNING;
        return null;
    }
}
