
package com.expensetracker.service;

import com.expensetracker.dto.BudgetRequest;
import com.expensetracker.dto.BudgetResponse;
import com.expensetracker.entity.*;
import com.expensetracker.repository.*;
import com.expensetracker.util.CurrentUser;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {

    @Mock BudgetRepository budgetRepository;
    @Mock CategoryRepository categoryRepository;
    @Mock AlertRepository alertRepository;
    @Mock TransactionAnalyticsRepository analyticsRepository;
    @Mock BudgetAlertService budgetAlertService;

    @InjectMocks BudgetService service;

    private User user;
    private Category food;

    private MockedStatic<CurrentUser> currentUserMock;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .name("Demo")
                .email("d@d.com")
                .build();

        food = Category.builder()
                .id(5L)
                .name("Food")
                .type(TransactionType.EXPENSE)
                .build();

        currentUserMock = mockStatic(CurrentUser.class);
        currentUserMock.when(CurrentUser::get).thenReturn(user);
        currentUserMock.when(CurrentUser::id).thenReturn(1L);

        lenient().when(categoryRepository.findById(5L))
                .thenReturn(Optional.of(food));
    }

    @AfterEach
    void tearDown() {
        currentUserMock.close();
    }

    @Test
    void createReturnsPercentAndStatus() {
        when(budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
                1L, 5L, 10, 2026
        )).thenReturn(Optional.empty());

        when(budgetRepository.save(any(Budget.class))).thenAnswer(i -> {
            Budget b = i.getArgument(0);
            b.setId(9L);
            return b;
        });

        when(analyticsRepository.sumByTypeAndCategory(
                any(), any(), any(), any(), any()
        )).thenReturn(new BigDecimal("4200"));

        BudgetResponse r = service.create(
                new BudgetRequest(5L, 10, 2026, new BigDecimal("5000"))
        );

        assertEquals(9L, r.id());
        assertEquals(0, new BigDecimal("84.0").compareTo(r.percentUsed()));
        assertEquals("WARNING", r.status());

        verify(budgetAlertService).evaluate(any(Budget.class));
    }

    @Test
    void duplicateBudgetIsConflict() {
        Budget existing = Budget.builder()
                .id(3L)
                .user(user)
                .category(food)
                .month(10)
                .year(2026)
                .limitAmount(new BigDecimal("100"))
                .build();

        when(budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(
                1L, 5L, 10, 2026
        )).thenReturn(Optional.of(existing));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.create(
                        new BudgetRequest(5L, 10, 2026, new BigDecimal("500"))
                )
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(budgetRepository, never()).save(any());
    }

    @Test
    void incomeCategoryIsRejected() {
        Category salary = Category.builder()
                .id(1L)
                .name("Salary")
                .type(TransactionType.INCOME)
                .build();

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(salary));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.create(
                        new BudgetRequest(1L, 10, 2026, new BigDecimal("500"))
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test
    void otherUsersCategoryIsNotFound() {
        User other = User.builder()
                .id(99L)
                .build();

        Category theirs = Category.builder()
                .id(7L)
                .name("Mine")
                .type(TransactionType.EXPENSE)
                .user(other)
                .build();

        when(categoryRepository.findById(7L))
                .thenReturn(Optional.of(theirs));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.create(
                        new BudgetRequest(7L, 10, 2026, new BigDecimal("500"))
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void deletingUnknownBudgetIsNotFound() {
        when(budgetRepository.findByIdAndUserId(42L, 1L))
                .thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> service.delete(42L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void deleteRemovesAlertsThenBudget() {
        Budget b = Budget.builder()
                .id(3L)
                .user(user)
                .category(food)
                .month(10)
                .year(2026)
                .limitAmount(new BigDecimal("100"))
                .build();

        when(budgetRepository.findByIdAndUserId(3L, 1L))
                .thenReturn(Optional.of(b));

        service.delete(3L);

        verify(alertRepository).deleteByBudgetId(3L);
        verify(budgetRepository).delete(b);
    }
}
