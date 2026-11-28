package com.expensetracker.dto;

import com.expensetracker.entity.Alert;
import java.time.LocalDateTime;

public record AlertResponse(Long id, Long budgetId, String type, String message,
                            boolean read, LocalDateTime createdAt) {
    public static AlertResponse from(Alert a) {
        return new AlertResponse(a.getId(), a.getBudget().getId(), a.getType().name(),
                a.getMessage(), a.isReadFlag(), a.getCreatedAt());
    }
}
