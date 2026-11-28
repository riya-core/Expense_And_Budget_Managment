
package com.expensetracker.service;

import com.expensetracker.entity.Alert;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:false}")
    private boolean mailEnabled;

    @Value("${app.mail.from:no-reply@expensetracker.com}")
    private String mailFrom;

    public NotificationService(
            @org.springframework.beans.factory.annotation.Autowired(required = false)
            JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendAlertEmail(Alert alert) {

        if (!mailEnabled || mailSender == null || alert == null) {
            return;
        }

        String recipient = alert.getUser().getEmail();

        if (recipient == null || recipient.isBlank()) {
            return;
        }

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(mailFrom);
        mail.setTo(recipient);
        mail.setSubject("Expense Tracker - Budget Alert: " + alert.getType());
        mail.setText(alert.getMessage());

        mailSender.send(mail);
    }

    public void sendBudgetAlert(String to, String subject, String message) {

        if (!mailEnabled || mailSender == null) {
            return;
        }

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(mailFrom);
        mail.setTo(to);
        mail.setSubject(subject);
        mail.setText(message);

        mailSender.send(mail);
    }
}
