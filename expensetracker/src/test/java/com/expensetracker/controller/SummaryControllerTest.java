
package com.expensetracker.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.expensetracker.dto.CategorySpendDto;
import com.expensetracker.dto.MonthlySummary;
import com.expensetracker.dto.TrendPoint;
import com.expensetracker.entity.TransactionType;
import com.expensetracker.service.AnalyticsService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class SummaryControllerTest {

    @Mock
    private AnalyticsService analyticsService;

    @InjectMocks
    private SummaryController summaryController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(summaryController)
                .build();
    }

    @Test
    void shouldGetMonthlySummary() throws Exception {

        MonthlySummary summary = new MonthlySummary(
                10,
                2026,
                new BigDecimal("10000.00"),
                new BigDecimal("4000.00"),
                new BigDecimal("6000.00")
        );

        when(analyticsService.monthly(10, 2026))
                .thenReturn(summary);

        mockMvc.perform(get("/api/summary/monthly")
                        .param("month", "10")
                        .param("year", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.month").value(10))
                .andExpect(jsonPath("$.year").value(2026))
                .andExpect(jsonPath("$.totalIncome").value(10000.00))
                .andExpect(jsonPath("$.totalExpense").value(4000.00))
                .andExpect(jsonPath("$.balance").value(6000.00));

        verify(analyticsService).monthly(10, 2026);
    }

    @Test
    void shouldGetMonthlySummaryWithDefaultMonthAndYear() throws Exception {

        when(analyticsService.monthly(null, null))
                .thenReturn(new MonthlySummary(
                        11,
                        2026,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO
                ));

        mockMvc.perform(get("/api/summary/monthly"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").value(0))
                .andExpect(jsonPath("$.totalExpense").value(0));

        verify(analyticsService).monthly(null, null);
    }

    @Test
    void shouldGetCategoryWiseSummary() throws Exception {

        List<CategorySpendDto> categories = List.of(
                new CategorySpendDto(
                        "Food",
                        new BigDecimal("2500.00")
                ),
                new CategorySpendDto(
                        "Travel",
                        new BigDecimal("1500.00")
                )
        );

        when(analyticsService.byCategory(
                10, 2026, TransactionType.EXPENSE))
                .thenReturn(categories);

        mockMvc.perform(get("/api/summary/by-category")
                        .param("month", "10")
                        .param("year", "2026")
                        .param("type", "EXPENSE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].category").value("Food"))
                .andExpect(jsonPath("$[0].total").value(2500.00))
                .andExpect(jsonPath("$[1].category").value("Travel"))
                .andExpect(jsonPath("$[1].total").value(1500.00));

        verify(analyticsService).byCategory(
                10, 2026, TransactionType.EXPENSE);
    }

    @Test
    void shouldGetCategorySummaryWithDefaultType() throws Exception {

        when(analyticsService.byCategory(null, null, null))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/summary/by-category"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(analyticsService).byCategory(null, null, null);
    }

    @Test
    void shouldGetMonthlyTrend() throws Exception {

        List<TrendPoint> trend = List.of(
                new TrendPoint(
                        "2026-09",
                        new BigDecimal("8000.00"),
                        new BigDecimal("3000.00")
                ),
                new TrendPoint(
                        "2026-10",
                        new BigDecimal("10000.00"),
                        new BigDecimal("4000.00")
                )
        );

        when(analyticsService.trend(6))
                .thenReturn(trend);

        mockMvc.perform(get("/api/summary/trend")
                        .param("months", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].label").value("2026-09"))
                .andExpect(jsonPath("$[0].income").value(8000.00))
                .andExpect(jsonPath("$[0].expense").value(3000.00))
                .andExpect(jsonPath("$[1].label").value("2026-10"));

        verify(analyticsService).trend(6);
    }

    @Test
    void shouldUseDefaultSixMonthsForTrend() throws Exception {

        when(analyticsService.trend(6))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/summary/trend"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(analyticsService).trend(6);
    }
}
