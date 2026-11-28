package com.expensetracker.controller;

import com.expensetracker.dto.AlertResponse;
import com.expensetracker.service.AlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    public List<AlertResponse> list() { return alertService.list(); }

    /** For the navbar bell badge. */
    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount() { return Map.of("count", alertService.unreadCount()); }

    @PutMapping("/{id}/read")
    public AlertResponse markRead(@PathVariable Long id) { return alertService.markRead(id); }

    @PutMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markAllRead() { alertService.markAllRead(); }
}
