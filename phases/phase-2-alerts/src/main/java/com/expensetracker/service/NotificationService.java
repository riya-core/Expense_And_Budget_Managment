package com.expensetracker.service;

import com.expensetracker.entity.Alert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean enabled;

    @Value("${app.mail.from:no-reply@expensetracker.local}")
    private String from;

    /** Never lets an email failure break the transaction that created the alert. */
    public void sendAlertEmail(Alert alert) {
        if (!enabled) return;
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setFrom(from);
            msg.setTo(alert.getUser().getEmail());
            msg.setSubject("Budget " + alert.getType() + " - Expense Tracker");
            msg.setText("Hi " + alert.getUser().getName() + ",\n\n" + alert.getMessage()
                    + "\n\nLog in to review your budgets.");
            mailSender.send(msg);
        } catch (Exception e) {
            log.warn("Could not send alert email: {}", e.getMessage());
        }
    }
}
