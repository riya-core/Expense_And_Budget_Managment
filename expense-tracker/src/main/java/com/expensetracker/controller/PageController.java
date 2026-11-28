package com.expensetracker.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Serves the Thymeleaf pages. The pages are public shells: the JavaScript in each page
 * sends the login token to /api/** (see docs/TEAM_CONTRACT.md section 9).
 */
@Controller
public class PageController {

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register() {
        return "register";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping("/transactions")
    public String transactions() {
        return "transactions";
    }

    @GetMapping("/budgets")
    public String budgets() {
        return "budgets";
    }

    @GetMapping("/reports")
    public String reports() {
        return "reports";
    }
}