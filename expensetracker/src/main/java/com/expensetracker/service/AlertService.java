package com.expensetracker.service;

import com.expensetracker.dto.AlertResponse;
import com.expensetracker.entity.Alert;
import com.expensetracker.repository.AlertRepository;
import com.expensetracker.util.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final AlertRepository alertRepository;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    public List<AlertResponse> list() {
        return alertRepository.findByUserIdOrderByCreatedAtDesc(currentUser.id())
                .stream().map(AlertResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount() {
        return alertRepository.countByUserIdAndReadFlagFalse(currentUser.id());
    }

    @Transactional
    public AlertResponse markRead(Long id) {
        Alert a = alertRepository.findByIdAndUserId(id, currentUser.id())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Alert not found"));
        a.setReadFlag(true);
        return AlertResponse.from(a);
    }

    @Transactional
    public void markAllRead() {
        alertRepository.findByUserIdAndReadFlagFalse(currentUser.id()).forEach(a -> a.setReadFlag(true));
    }
}
