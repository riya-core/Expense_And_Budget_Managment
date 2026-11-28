
package com.expensetracker.controller;

import com.expensetracker.service.ReportService;
import com.expensetracker.util.CurrentUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    @Mock
    private ReportService reportService;

    @InjectMocks
    private ReportController reportController;

    private MockMvc mockMvc;
    private MockedStatic<CurrentUser> currentUserMock;

    @BeforeEach
    void setUp() {
        currentUserMock = mockStatic(CurrentUser.class);
        currentUserMock.when(CurrentUser::id).thenReturn(1L);

        mockMvc = MockMvcBuilders
                .standaloneSetup(reportController)
                .build();
    }

    @AfterEach
    void tearDown() {
        currentUserMock.close();
    }

    @Test
    void downloadPdfReportSuccessfully() throws Exception {
        byte[] content = "%PDF-1.5 test report"
                .getBytes(StandardCharsets.UTF_8);

        when(reportService.monthly(1L, 10, 2026, "pdf"))
                .thenReturn(new ReportService.Report(
                        content,
                        "application/pdf",
                        "report-2026-10.pdf"
                ));

        mockMvc.perform(get("/api/reports/monthly")
                        .param("month", "10")
                        .param("year", "2026")
                        .param("format", "pdf"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF))
                .andExpect(header().string(
                        "Content-Disposition",
                        org.hamcrest.Matchers.containsString("report-2026-10.pdf")
                ))
                .andExpect(content().bytes(content));

        verify(reportService).monthly(1L, 10, 2026, "pdf");
    }

    @Test
    void downloadExcelReportSuccessfully() throws Exception {
        byte[] content = "excel test".getBytes(StandardCharsets.UTF_8);

        when(reportService.monthly(1L, 10, 2026, "xlsx"))
                .thenReturn(new ReportService.Report(
                        content,
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                        "report-2026-10.xlsx"
                ));

        mockMvc.perform(get("/api/reports/monthly")
                        .param("month", "10")
                        .param("year", "2026")
                        .param("format", "xlsx"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Content-Disposition",
                        org.hamcrest.Matchers.containsString("report-2026-10.xlsx")
                ))
                .andExpect(content().bytes(content));

        verify(reportService).monthly(1L, 10, 2026, "xlsx");
    }

    @Test
    void downloadCsvReportSuccessfully() throws Exception {
        byte[] content = "Summary,10/2026"
                .getBytes(StandardCharsets.UTF_8);

        when(reportService.monthly(1L, 10, 2026, "csv"))
                .thenReturn(new ReportService.Report(
                        content,
                        "text/csv; charset=UTF-8",
                        "report-2026-10.csv"
                ));

        mockMvc.perform(get("/api/reports/monthly")
                        .param("month", "10")
                        .param("year", "2026")
                        .param("format", "csv"))
                .andExpect(status().isOk())
                .andExpect(header().string(
                        "Content-Disposition",
                        org.hamcrest.Matchers.containsString("report-2026-10.csv")
                ))
                .andExpect(content().bytes(content));

        verify(reportService).monthly(1L, 10, 2026, "csv");
    }

    @Test
    void defaultFormatIsPdf() throws Exception {
        byte[] content = "%PDF-test".getBytes(StandardCharsets.UTF_8);

        when(reportService.monthly(1L, 10, 2026, "pdf"))
                .thenReturn(new ReportService.Report(
                        content,
                        "application/pdf",
                        "report-2026-10.pdf"
                ));

        mockMvc.perform(get("/api/reports/monthly")
                        .param("month", "10")
                        .param("year", "2026"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));

        verify(reportService).monthly(1L, 10, 2026, "pdf");
    }

    @Test
    void invalidFormatReturnsBadRequest() throws Exception {
        when(reportService.monthly(1L, 10, 2026, "docx"))
                .thenThrow(new ResponseStatusException(
                        org.springframework.http.HttpStatus.BAD_REQUEST,
                        "format must be pdf, xlsx or csv"
                ));

        mockMvc.perform(get("/api/reports/monthly")
                        .param("month", "10")
                        .param("year", "2026")
                        .param("format", "docx"))
                .andExpect(status().isBadRequest());

        verify(reportService).monthly(1L, 10, 2026, "docx");
    }
}
