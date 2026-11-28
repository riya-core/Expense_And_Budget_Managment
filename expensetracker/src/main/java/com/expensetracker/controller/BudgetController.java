package com.expensetracker.controller;
import com.expensetracker.dto.BudgetResponse;
import com.expensetracker.dto.*;
import com.expensetracker.service.BudgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @GetMapping
    public List<BudgetResponse> list(@RequestParam(required = false) Integer month,
                                     @RequestParam(required = false) Integer year) {
        return budgetService.list(month, year);
    }

    @GetMapping("/{id}")
    public BudgetResponse get(@PathVariable Long id) { return budgetService.get(id); }

    @PostMapping
    public ResponseEntity<BudgetResponse> create(@Valid @RequestBody BudgetRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(budgetService.create(req));
    }

    @PutMapping("/{id}")
    public BudgetResponse update(@PathVariable Long id, @Valid @RequestBody BudgetRequest req) {
        return budgetService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { budgetService.delete(id); }
}
