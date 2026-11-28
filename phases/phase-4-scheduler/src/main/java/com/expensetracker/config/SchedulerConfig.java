package com.expensetracker.config;

import com.expensetracker.service.BudgetAlertService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@Configuration
@EnableScheduling
@RequiredArgsConstructor
@Slf4j
public class SchedulerConfig {

    private final BudgetAlertService budgetAlertService;

    /** Every day at 08:00 server time. For quick testing use "0 * * * * *" (every minute). */
    @Scheduled(cron = "${app.alerts.cron:0 0 8 * * *}")
    public void dailyBudgetCheck() {
        log.info("Running daily budget check");
        budgetAlertService.recheckAll();
    }
}
