package com.expensetracker.repository;

import com.expensetracker.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    Optional<Budget> findByIdAndUserId(Long id, Long userId);

    Optional<Budget> findByUserIdAndCategoryIdAndMonthAndYear(Long userId, Long categoryId, int month, int year);

    List<Budget> findByUserIdAndMonthAndYear(Long userId, int month, int year);

    List<Budget> findByUserIdOrderByYearDescMonthDesc(Long userId);

    List<Budget> findByMonthAndYear(int month, int year);
}
