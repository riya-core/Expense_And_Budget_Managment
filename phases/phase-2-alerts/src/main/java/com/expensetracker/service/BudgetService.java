package com.expensetracker.service;

import com.expensetracker.dto.*;
import com.expensetracker.entity.*;
import com.expensetracker.repository.*;
import com.expensetracker.util.BudgetMath;
import com.expensetracker.util.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;   // Person 1
    private final AlertRepository alertRepository;
    private final TransactionAnalyticsRepository analyticsRepository;
    private final BudgetAlertService budgetAlertService;
    private final CurrentUser currentUser;

    @Transactional
    public BudgetResponse create(BudgetRequest req) {
        User user = currentUser.get();
        Category category = resolveCategory(req.categoryId(), user.getId());
        ensureUnique(user.getId(), category.getId(), req.month(), req.year(), null);

        Budget saved = budgetRepository.save(Budget.builder()
                .user(user).category(category)
                .month(req.month()).year(req.year()).limitAmount(req.limitAmount()).build());
        budgetAlertService.evaluate(saved);   // spending may already be over the new limit
        return toResponse(saved);
    }

    @Transactional
    public BudgetResponse update(Long id, BudgetRequest req) {
        Long uid = currentUser.id();
        Budget b = budgetRepository.findByIdAndUserId(id, uid)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Budget not found"));
        Category category = resolveCategory(req.categoryId(), uid);
        ensureUnique(uid, category.getId(), req.month(), req.year(), id);

        b.setCategory(category);
        b.setMonth(req.month());
        b.setYear(req.year());
        b.setLimitAmount(req.limitAmount());
        // Limit changed, so old alerts no longer describe reality: reset and re-evaluate.
        alertRepository.deleteByBudgetId(b.getId());
        budgetAlertService.evaluate(b);
        return toResponse(b);
    }

    @Transactional
    public void delete(Long id) {
        Budget b = budgetRepository.findByIdAndUserId(id, currentUser.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Budget not found"));
        alertRepository.deleteByBudgetId(b.getId());
        budgetRepository.delete(b);
    }

    @Transactional(readOnly = true)
    public BudgetResponse get(Long id) {
        return budgetRepository.findByIdAndUserId(id, currentUser.id()).map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Budget not found"));
    }

    /** month/year both null -> all budgets; otherwise the given month. */
    @Transactional(readOnly = true)
    public List<BudgetResponse> list(Integer month, Integer year) {
        Long uid = currentUser.id();
        List<Budget> budgets = (month != null && year != null)
                ? budgetRepository.findByUserIdAndMonthAndYear(uid, month, year)
                : budgetRepository.findByUserIdOrderByYearDescMonthDesc(uid);
        return budgets.stream().map(this::toResponse).toList();
    }

    // ---- helpers ----
    private Category resolveCategory(Long categoryId, Long uid) {
        Category c = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        boolean visible = c.getUser() == null || c.getUser().getId().equals(uid);
        if (!visible) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found");
        if (c.getType() != TransactionType.EXPENSE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Budgets can only be set on EXPENSE categories");
        }
        return c;
    }

    private void ensureUnique(Long uid, Long cid, int month, int year, Long ignoreId) {
        budgetRepository.findByUserIdAndCategoryIdAndMonthAndYear(uid, cid, month, year)
                .filter(existing -> !existing.getId().equals(ignoreId))
                .ifPresent(x -> { throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "A budget already exists for this category and month"); });
    }

    private BudgetResponse toResponse(Budget b) {
        YearMonth ym = YearMonth.of(b.getYear(), b.getMonth());
        BigDecimal spent = analyticsRepository.sumByTypeAndCategory(
                b.getUser().getId(), b.getCategory().getId(),
                TransactionType.EXPENSE, ym.atDay(1), ym.atEndOfMonth());
        BigDecimal pct = BudgetMath.percent(spent, b.getLimitAmount());
        return new BudgetResponse(b.getId(), b.getCategory().getId(), b.getCategory().getName(),
                b.getMonth(), b.getYear(), b.getLimitAmount(), spent, pct, BudgetMath.status(pct));
    }
}
