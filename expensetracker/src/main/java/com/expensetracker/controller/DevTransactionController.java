package com.expensetracker.controller;

import com.expensetracker.entity.*;
import com.expensetracker.repository.*;
import com.expensetracker.service.BudgetAlertService;
import com.expensetracker.util.CurrentUser;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

/**
 * STAND-IN for Person 1's transaction API so you can test the alert hook end to end.
 * Note the single line `budgetAlertService.check(saved)`: that is exactly what Person 1 adds.
 * Standalone profile only; delete when Person 1's real controller is merged.
 */
@RestController
@RequestMapping("/api/transactions")
@Profile("standalone")
@RequiredArgsConstructor
public class DevTransactionController {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final CurrentUser currentUser;
    private final BudgetAlertService budgetAlertService;

    public record Req(@NotNull Long categoryId, @NotNull TransactionType type,
                      @NotNull @DecimalMin("0.01") BigDecimal amount,
                      String description, @NotNull LocalDate date) {}

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Map<String, Object> create(@Valid @RequestBody Req r) {
        Category c = categoryRepository.findById(r.categoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        Transaction saved = transactionRepository.save(Transaction.builder()
                .user(currentUser.get()).category(c).type(r.type()).amount(r.amount())
                .description(r.description()).date(r.date()).build());
        budgetAlertService.check(saved);      // <-- THE HOOK
        return Map.of("id", saved.getId(), "message", "saved");
    }
}
