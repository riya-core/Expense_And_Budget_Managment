package com.expensetracker.controller;

import com.expensetracker.dto.*;
import com.expensetracker.entity.TransactionType;
import com.expensetracker.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/summary")
@RequiredArgsConstructor
public class SummaryController {

    private final AnalyticsService analyticsService;

    /** {"month":5,"year":2026,"totalIncome":..,"totalExpense":..,"balance":..} */
    @GetMapping("/monthly")
    public MonthlySummary monthly(@RequestParam(required = false) Integer month,
                                  @RequestParam(required = false) Integer year) {
        return analyticsService.monthly(month, year);
    }

    /** [{"category":"Food","total":1200.00}, ...] -> pie chart */
    @GetMapping("/by-category")
    public List<CategorySpendDto> byCategory(@RequestParam(required = false) Integer month,
                                             @RequestParam(required = false) Integer year,
                                             @RequestParam(required = false) TransactionType type) {
        return analyticsService.byCategory(month, year, type);
    }

    /** [{"label":"2026-03","income":..,"expense":..}, ...] -> bar/line chart */
    @GetMapping("/trend")
    public List<TrendPoint> trend(@RequestParam(defaultValue = "6") int months) {
        return analyticsService.trend(months);
    }
}
