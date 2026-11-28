
package com.expensetracker.service;

import com.expensetracker.dto.MonthlySummary;
import com.expensetracker.dto.TrendPoint;
import com.expensetracker.dto.TrendRow;
import com.expensetracker.entity.TransactionType;
import com.expensetracker.repository.TransactionAnalyticsRepository;
import com.expensetracker.util.CurrentUser;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    TransactionAnalyticsRepository repo;

    @InjectMocks
    AnalyticsService service;

    private MockedStatic<CurrentUser> currentUserMock;

    @BeforeEach
    void setUp() {
        currentUserMock = mockStatic(CurrentUser.class);
        currentUserMock.when(CurrentUser::id).thenReturn(1L);
    }

    @AfterEach
    void tearDown() {
        currentUserMock.close();
    }

    @Test
    void monthlyBalanceIsIncomeMinusExpense() {

        when(repo.sumByType(
                eq(1L), eq(TransactionType.INCOME), any(), any()))
                .thenReturn(new BigDecimal("1000"));

        when(repo.sumByType(
                eq(1L), eq(TransactionType.EXPENSE), any(), any()))
                .thenReturn(new BigDecimal("400"));

        MonthlySummary s = service.monthly(10, 2026);

        assertEquals(10, s.month());
        assertEquals(2026, s.year());
        assertEquals(0, new BigDecimal("600").compareTo(s.balance()));
    }

    @Test
    void trendHasOnePointPerMonthAndFillsGapsWithZero() {

        YearMonth now = YearMonth.now();

        when(repo.trendRows(eq(1L), any(), any()))
                .thenReturn(List.of(
                        new TrendRow(
                                now.getYear(),
                                now.getMonthValue(),
                                TransactionType.EXPENSE,
                                new BigDecimal("100")
                        )
                ));

        List<TrendPoint> points = service.trend(3);

        assertEquals(3, points.size());

        assertEquals(now.minusMonths(2).toString(), points.get(0).label());
        assertEquals(0, BigDecimal.ZERO.compareTo(points.get(0).expense()));

        assertEquals(now.toString(), points.get(2).label());
        assertEquals(0, new BigDecimal("100").compareTo(points.get(2).expense()));
        assertEquals(0, BigDecimal.ZERO.compareTo(points.get(2).income()));
    }

    @Test
    void trendMonthsAreClampedToBetween1And24() {

        when(repo.trendRows(eq(1L), any(), any()))
                .thenReturn(List.of());

        assertEquals(24, service.trend(500).size());
        assertEquals(1, service.trend(0).size());
    }
}
