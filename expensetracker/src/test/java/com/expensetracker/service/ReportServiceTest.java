package com.expensetracker.service;

import com.expensetracker.dto.CategorySpendDto;
import com.expensetracker.dto.MonthlySummary;
import com.expensetracker.entity.Category;
import com.expensetracker.entity.Transaction;
import com.expensetracker.entity.TransactionType;
import com.expensetracker.repository.TransactionAnalyticsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock TransactionAnalyticsRepository repo;
    @Mock AnalyticsService analyticsService;
    @InjectMocks ReportService service;

    @BeforeEach
    void stubData() {
        Category food = Category.builder().name("Food").type(TransactionType.EXPENSE).build();
        Transaction tx = Transaction.builder().type(TransactionType.EXPENSE).amount(new BigDecimal("250.00"))
                .date(LocalDate.of(2026, 10, 5)).description("Lunch").category(food).build();

        lenient().when(analyticsService.monthlyFor(eq(1L), any(YearMonth.class)))
                .thenReturn(new MonthlySummary(10, 2026, new BigDecimal("1000"), new BigDecimal("250"), new BigDecimal("750")));
        lenient().when(repo.spendByCategory(eq(1L), eq(TransactionType.EXPENSE), any(), any()))
                .thenReturn(List.of(new CategorySpendDto("Food", new BigDecimal("250.00"))));
        lenient().when(repo.findForReport(eq(1L), any(), any())).thenReturn(List.of(tx));
    }

    @Test
    void csvContainsTransactionAndCategory() {
        ReportService.Report r = service.monthly(1L, 10, 2026, "csv");
        String text = new String(r.content(), StandardCharsets.UTF_8);
        assertTrue(text.contains("Lunch"));
        assertTrue(text.contains("Food"));
        assertEquals("report-2026-10.csv", r.filename());
    }

    @Test
    void pdfIsAValidPdfFile() {
        ReportService.Report r = service.monthly(1L, 10, 2026, "pdf");
        assertEquals("application/pdf", r.contentType());
        assertTrue(new String(r.content(), 0, 4, StandardCharsets.US_ASCII).startsWith("%PDF"));
    }

    @Test
    void xlsxIsAZipContainer() {
        ReportService.Report r = service.monthly(1L, 10, 2026, "xlsx");
        assertEquals('P', (char) r.content()[0]);
        assertEquals('K', (char) r.content()[1]);
        assertEquals("report-2026-10.xlsx", r.filename());
    }

    @Test
    void unknownFormatIsRejected() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.monthly(1L, 10, 2026, "docx"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void invalidMonthIsRejected() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.monthly(1L, 13, 2026, "csv"));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }
}
