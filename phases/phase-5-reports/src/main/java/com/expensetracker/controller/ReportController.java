package com.expensetracker.controller;

import com.expensetracker.service.ReportService;
import com.expensetracker.util.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final CurrentUser currentUser;

    @GetMapping("/monthly")
    public ResponseEntity<byte[]> monthly(@RequestParam(required = false) Integer month,
                                          @RequestParam(required = false) Integer year,
                                          @RequestParam(defaultValue = "pdf") String format) {
        YearMonth now = YearMonth.now();
        ReportService.Report r = reportService.monthly(currentUser.id(),
                month == null ? now.getMonthValue() : month,
                year == null ? now.getYear() : year, format);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(r.filename()).build().toString())
                .contentType(MediaType.parseMediaType(r.contentType()))
                .contentLength(r.content().length)
                .body(r.content());
    }
}
