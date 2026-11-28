package com.expensetracker.service;

import com.expensetracker.entity.*;
import com.expensetracker.repository.*;
import com.expensetracker.util.BudgetMath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BudgetAlertServiceTest {

    @Mock BudgetRepository budgetRepository;
    @Mock AlertRepository alertRepository;
    @Mock TransactionAnalyticsRepository analyticsRepository;
    @Mock NotificationService notificationService;
    @InjectMocks BudgetAlertService service;

    private static BigDecimal bd(String s) { return new BigDecimal(s); }

    @Test void below80PercentGivesNoAlert() {
        assertNull(BudgetAlertService.decide(bd("79.99"), bd("100")));
    }
    @Test void exactly80PercentIsWarning() {
        assertEquals(AlertType.WARNING, BudgetAlertService.decide(bd("80"), bd("100")));
    }
    @Test void exactly100PercentIsExceeded() {
        assertEquals(AlertType.EXCEEDED, BudgetAlertService.decide(bd("100"), bd("100")));
    }
    @Test void overLimitIsExceeded() {
        assertEquals(AlertType.EXCEEDED, BudgetAlertService.decide(bd("250"), bd("100")));
    }
    @Test void zeroLimitIsIgnored() {
        assertNull(BudgetAlertService.decide(bd("10"), BigDecimal.ZERO));
    }
    @Test void percentAndStatus() {
        assertEquals(bd("85.0"), BudgetMath.percent(bd("85"), bd("100")));
        assertEquals("WARNING", BudgetMath.status(bd("85.0")));
        assertEquals("OK", BudgetMath.status(bd("10")));
        assertEquals("EXCEEDED", BudgetMath.status(bd("100")));
    }

    private Budget budget() {
        User u = mock(User.class);
        lenient().when(u.getId()).thenReturn(1L);
        Category c = mock(Category.class);
        lenient().when(c.getId()).thenReturn(2L);
        lenient().when(c.getName()).thenReturn("Food");
        return Budget.builder().id(5L).user(u).category(c).month(5).year(2026).limitAmount(bd("1000")).build();
    }

    @Test void evaluateCreatesWarningOnce() {
        Budget b = budget();
        when(analyticsRepository.sumByTypeAndCategory(any(), any(), any(), any(), any())).thenReturn(bd("850"));
        when(alertRepository.existsByBudgetIdAndType(5L, AlertType.WARNING)).thenReturn(false);
        when(alertRepository.save(any(Alert.class))).thenAnswer(i -> i.getArgument(0));

        service.evaluate(b);

        ArgumentCaptor<Alert> cap = ArgumentCaptor.forClass(Alert.class);
        verify(alertRepository).save(cap.capture());
        assertEquals(AlertType.WARNING, cap.getValue().getType());
        verify(notificationService).sendAlertEmail(any());
    }

    @Test void evaluateDoesNotDuplicateAlerts() {
        Budget b = budget();
        when(analyticsRepository.sumByTypeAndCategory(any(), any(), any(), any(), any())).thenReturn(bd("1200"));
        when(alertRepository.existsByBudgetIdAndType(5L, AlertType.EXCEEDED)).thenReturn(true);

        service.evaluate(b);

        verify(alertRepository, never()).save(any());
    }
}
