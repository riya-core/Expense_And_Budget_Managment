package com.expensetracker.repository;

import com.expensetracker.entity.Alert;
import com.expensetracker.entity.AlertType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Alert> findByIdAndUserId(Long id, Long userId);

    boolean existsByBudgetIdAndType(Long budgetId, AlertType type);

    long countByUserIdAndReadFlagFalse(Long userId);

    List<Alert> findByUserIdAndReadFlagFalse(Long userId);

    void deleteByBudgetId(Long budgetId);
}
