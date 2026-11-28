
package com.expensetracker.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.expensetracker.dto.BudgetRequest;
import com.expensetracker.dto.BudgetResponse;
import com.expensetracker.service.BudgetService;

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
class BudgetControllerTest {

    @Mock
    private BudgetService budgetService;

    @InjectMocks
    private BudgetController budgetController;

    private MockMvc mockMvc;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(budgetController)
                .build();
    }

    private BudgetResponse sampleResponse() {
        return new BudgetResponse(
                1L,
                5L,
                "Food",
                10,
                2026,
                new BigDecimal("5000.00"),
                new BigDecimal("2000.00"),
                new BigDecimal("40.00"),
                "OK"
        );
    }

    private BudgetRequest sampleRequest() {
        return new BudgetRequest(
                5L,
                10,
                2026,
                new BigDecimal("5000.00")
        );
    }

    @Test
    void shouldGetAllBudgets() throws Exception {
        when(budgetService.list(null, null))
                .thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/budgets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].categoryName").value("Food"));

        verify(budgetService).list(null, null);
    }

    @Test
    void shouldGetBudgetsByMonthAndYear() throws Exception {
        when(budgetService.list(10, 2026))
                .thenReturn(List.of(sampleResponse()));

        mockMvc.perform(get("/api/budgets")
                        .param("month", "10")
                        .param("year", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].month").value(10))
                .andExpect(jsonPath("$[0].year").value(2026));
    }

    @Test
    void shouldGetBudgetById() throws Exception {
        when(budgetService.get(1L))
                .thenReturn(sampleResponse());

        mockMvc.perform(get("/api/budgets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.categoryName").value("Food"));
    }

    @Test
    void shouldCreateBudget() throws Exception {
        when(budgetService.create(any(BudgetRequest.class)))
                .thenReturn(sampleResponse());

        mockMvc.perform(post("/api/budgets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.limitAmount").value(5000.00));
    }

    @Test
    void shouldUpdateBudget() throws Exception {
        when(budgetService.update(eq(1L), any(BudgetRequest.class)))
                .thenReturn(sampleResponse());

        mockMvc.perform(put("/api/budgets/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldDeleteBudget() throws Exception {
        doNothing().when(budgetService).delete(1L);

        mockMvc.perform(delete("/api/budgets/1"))
                .andExpect(status().isNoContent());

        verify(budgetService).delete(1L);
    }
}
