package com.expensetracker.service;

import com.expensetracker.dto.*;
import com.expensetracker.entity.TransactionType;
import com.expensetracker.repository.TransactionAnalyticsRepository;
import com.expensetracker.util.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AnalyticsService {

    private final TransactionAnalyticsRepository repo;
    private final CurrentUser currentUser;

    public MonthlySummary monthly(Integer month, Integer year) {
        return monthlyFor(currentUser.id(), resolve(month, year));
    }

    public List<CategorySpendDto> byCategory(Integer month, Integer year, TransactionType type) {
        YearMonth ym = resolve(month, year);
        return repo.spendByCategory(currentUser.id(),
                type == null ? TransactionType.EXPENSE : type, ym.atDay(1), ym.atEndOfMonth());
    }

    /** Last N months (default 6), oldest first, with zero-filled gaps so charts have no holes. */
    public List<TrendPoint> trend(int months) {
        int n = Math.max(1, Math.min(months, 24));
        YearMonth end = YearMonth.now();
        YearMonth start = end.minusMonths(n - 1L);

        Map<YearMonth, BigDecimal[]> acc = new LinkedHashMap<>();   // [income, expense]
        for (int i = 0; i < n; i++) acc.put(start.plusMonths(i), new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});

        for (TrendRow r : repo.trendRows(currentUser.id(), start.atDay(1), end.atEndOfMonth())) {
            BigDecimal[] slot = acc.get(YearMonth.of(r.year(), r.month()));
            if (slot == null) continue;
            slot[r.type() == TransactionType.INCOME ? 0 : 1] = r.total();
        }
        List<TrendPoint> out = new ArrayList<>();
        acc.forEach((ym, v) -> out.add(new TrendPoint(ym.toString(), v[0], v[1])));
        return out;
    }

    /** Also used by ReportService. */
    public MonthlySummary monthlyFor(Long uid, YearMonth ym) {
        BigDecimal income = repo.sumByType(uid, TransactionType.INCOME, ym.atDay(1), ym.atEndOfMonth());
        BigDecimal expense = repo.sumByType(uid, TransactionType.EXPENSE, ym.atDay(1), ym.atEndOfMonth());
        return new MonthlySummary(ym.getMonthValue(), ym.getYear(), income, expense, income.subtract(expense));
    }

    static YearMonth resolve(Integer month, Integer year) {
        YearMonth now = YearMonth.now();
        return YearMonth.of(year == null ? now.getYear() : year, month == null ? now.getMonthValue() : month);
    }
}
