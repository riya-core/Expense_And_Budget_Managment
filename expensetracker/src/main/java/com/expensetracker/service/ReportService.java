package com.expensetracker.service;

import com.expensetracker.dto.CategorySpendDto;
import com.expensetracker.dto.MonthlySummary;
import com.expensetracker.entity.Transaction;
import com.expensetracker.entity.TransactionType;
import com.expensetracker.repository.TransactionAnalyticsRepository;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.opencsv.CSVWriter;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    public record Report(byte[] content, String contentType, String filename) {}

    private final TransactionAnalyticsRepository repo;
    private final AnalyticsService analyticsService;

    public Report monthly(Long uid, int month, int year, String format) {
        YearMonth ym;
        try {
            ym = YearMonth.of(year, month);
        } catch (java.time.DateTimeException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid month/year");
        }
        MonthlySummary summary = analyticsService.monthlyFor(uid, ym);
        List<CategorySpendDto> byCat = repo.spendByCategory(uid, TransactionType.EXPENSE, ym.atDay(1), ym.atEndOfMonth());
        List<Transaction> txs = repo.findForReport(uid, ym.atDay(1), ym.atEndOfMonth());
        String base = "report-" + ym;

        try {
            return switch (format.toLowerCase()) {
                case "pdf" -> new Report(pdf(ym, summary, byCat, txs), "application/pdf", base + ".pdf");
                case "xlsx" -> new Report(xlsx(summary, byCat, txs),
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", base + ".xlsx");
                case "csv" -> new Report(csv(summary, byCat, txs), "text/csv; charset=UTF-8", base + ".csv");
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "format must be pdf, xlsx or csv");
            };
        } catch (IOException | DocumentException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not generate report");
        }
    }

    // ---------- CSV ----------
    private byte[] csv(MonthlySummary s, List<CategorySpendDto> byCat, List<Transaction> txs) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});   // BOM so Excel opens UTF-8 correctly
        try (CSVWriter w = new CSVWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8))) {
            w.writeNext(new String[]{"Summary", s.month() + "/" + s.year()});
            w.writeNext(new String[]{"Total income", s.totalIncome().toPlainString()});
            w.writeNext(new String[]{"Total expense", s.totalExpense().toPlainString()});
            w.writeNext(new String[]{"Balance", s.balance().toPlainString()});
            w.writeNext(new String[]{});
            w.writeNext(new String[]{"Category", "Spent"});
            byCat.forEach(c -> w.writeNext(new String[]{c.category(), c.total().toPlainString()}));
            w.writeNext(new String[]{});
            w.writeNext(new String[]{"Date", "Type", "Category", "Description", "Amount"});
            for (Transaction t : txs) {
                w.writeNext(new String[]{String.valueOf(t.getDate()), t.getType().name(), catName(t),
                        t.getDescription() == null ? "" : t.getDescription(), t.getAmount().toPlainString()});
            }
        }
        return out.toByteArray();
    }

    // ---------- XLSX (Apache POI) ----------
    private byte[] xlsx(MonthlySummary s, List<CategorySpendDto> byCat, List<Transaction> txs) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            CellStyle bold = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font f = wb.createFont();
            f.setBold(true);
            bold.setFont(f);

            Sheet sum = wb.createSheet("Summary");
            row(sum, 0, bold, "Month", s.month() + "/" + s.year());
            sum.createRow(1).createCell(0).setCellValue("Total income");
            sum.getRow(1).createCell(1).setCellValue(s.totalIncome().doubleValue());
            sum.createRow(2).createCell(0).setCellValue("Total expense");
            sum.getRow(2).createCell(1).setCellValue(s.totalExpense().doubleValue());
            sum.createRow(3).createCell(0).setCellValue("Balance");
            sum.getRow(3).createCell(1).setCellValue(s.balance().doubleValue());
            row(sum, 5, bold, "Category", "Spent");
            int r = 6;
            for (CategorySpendDto c : byCat) {
                Row row = sum.createRow(r++);
                row.createCell(0).setCellValue(c.category());
                row.createCell(1).setCellValue(c.total().doubleValue());
            }
            sum.autoSizeColumn(0);
            sum.autoSizeColumn(1);

            Sheet tx = wb.createSheet("Transactions");
            row(tx, 0, bold, "Date", "Type", "Category", "Description", "Amount");
            int i = 1;
            for (Transaction t : txs) {
                Row row = tx.createRow(i++);
                row.createCell(0).setCellValue(String.valueOf(t.getDate()));
                row.createCell(1).setCellValue(t.getType().name());
                row.createCell(2).setCellValue(catName(t));
                row.createCell(3).setCellValue(t.getDescription() == null ? "" : t.getDescription());
                row.createCell(4).setCellValue(t.getAmount().doubleValue());
            }
            for (int c = 0; c < 5; c++) tx.autoSizeColumn(c);

            wb.write(out);
            return out.toByteArray();
        }
    }

    private static void row(Sheet sheet, int idx, CellStyle style, String... values) {
        Row row = sheet.createRow(idx);
        for (int c = 0; c < values.length; c++) {
            Cell cell = row.createCell(c);
            cell.setCellValue(values[c]);
            cell.setCellStyle(style);
        }
    }

    // ---------- PDF (OpenPDF) ----------
    private byte[] pdf(YearMonth ym, MonthlySummary s, List<CategorySpendDto> byCat, List<Transaction> txs)
            throws DocumentException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
        PdfWriter.getInstance(doc, out);
        doc.open();

        Font h1 = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
        Font h2 = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13);
        Font body = FontFactory.getFont(FontFactory.HELVETICA, 11);
        Font th = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
        Font td = FontFactory.getFont(FontFactory.HELVETICA, 10);

        doc.add(new Paragraph("Monthly Report - " + ym, h1));
        doc.add(new Paragraph(" "));
        doc.add(new Paragraph("Total income:  " + s.totalIncome(), body));
        doc.add(new Paragraph("Total expense: " + s.totalExpense(), body));
        doc.add(new Paragraph("Balance:       " + s.balance(), body));
        doc.add(new Paragraph(" "));

        doc.add(new Paragraph("Spending by category", h2));
        PdfPTable cat = new PdfPTable(new float[]{3, 1});
        cat.setWidthPercentage(100);
        header(cat, th, "Category", "Spent");
        byCat.forEach(c -> {
            cat.addCell(new Phrase(c.category(), td));
            cat.addCell(new Phrase(c.total().toPlainString(), td));
        });
        doc.add(cat);
        doc.add(new Paragraph(" "));

        doc.add(new Paragraph("Transactions", h2));
        PdfPTable t = new PdfPTable(new float[]{1.4f, 1.1f, 2f, 3f, 1.3f});
        t.setWidthPercentage(100);
        header(t, th, "Date", "Type", "Category", "Description", "Amount");
        for (Transaction x : txs) {
            t.addCell(new Phrase(String.valueOf(x.getDate()), td));
            t.addCell(new Phrase(x.getType().name(), td));
            t.addCell(new Phrase(catName(x), td));
            t.addCell(new Phrase(x.getDescription() == null ? "" : x.getDescription(), td));
            t.addCell(new Phrase(x.getAmount().toPlainString(), td));
        }
        doc.add(t);
        doc.close();
        return out.toByteArray();
    }

    private static void header(PdfPTable table, Font font, String... cols) {
        for (String c : cols) {
            PdfPCell cell = new PdfPCell(new Phrase(c, font));
            cell.setBackgroundColor(new Color(52, 73, 94));
            table.addCell(cell);
        }
    }

    private static String catName(Transaction t) {
        return t.getCategory() == null ? "Uncategorized" : t.getCategory().getName();
    }
}
