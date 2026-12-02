
package com.monevo.controller;

import com.monevo.model.Transaction;
import com.monevo.service.TransactionService;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

@Controller
public class ExportController {

    private final TransactionService transactionService;

    public ExportController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // CSV EXPORT
    @GetMapping("/transactions/export")
    public void exportCSV(HttpServletResponse response) throws IOException {

        List<Transaction> transactions =
                transactionService.getAllTransactions();

        response.setContentType("text/csv; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=\"monevo-transactions.csv\""
        );

        var writer = response.getWriter();
        writer.write('\uFEFF');
        writer.println("Date,Type,Category,Description,Amount");

        for (Transaction t : transactions) {
            writer.println(
                    csv(t.getDate() == null ? "" : t.getDate().toString()) + "," +
                            csv(t.getType()) + "," +
                            csv(t.getCategory()) + "," +
                            csv(t.getDescription()) + "," +
                            csv(String.format(Locale.US, "%.2f", t.getAmount()))
            );
        }

        writer.flush();
    }

    private String csv(String value) {
        if (value == null) {
            value = "";
        }
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // PDF EXPORT
    @GetMapping("/transactions/export/pdf")
    public void exportPDF(HttpServletResponse response) throws IOException {

        List<Transaction> transactions =
                transactionService.getAllTransactions();

        double totalIncome = transactions.stream()
                .filter(t -> "INCOME".equalsIgnoreCase(t.getType()))
                .mapToDouble(Transaction::getAmount).sum();

        double totalExpenses = transactions.stream()
                .filter(t -> "EXPENSE".equalsIgnoreCase(t.getType()))
                .mapToDouble(Transaction::getAmount).sum();

        double balance = totalIncome - totalExpenses;

        response.setContentType("application/pdf");
        response.setHeader(
                "Content-Disposition",
                "attachment; filename=\"monevo-report.pdf\""
        );

        try (PDDocument document = new PDDocument()) {

            PDType1Font regular = new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA);

            PDType1Font bold = new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA_BOLD);

            int pageCount = Math.max(1, (transactions.size() + 29) / 30);

            for (int pageNumber = 0; pageNumber < pageCount; pageNumber++) {

                PDPage page = new PDPage(PDRectangle.A4);
                document.addPage(page);

                try (PDPageContentStream content =
                             new PDPageContentStream(document, page)) {

                    writeText(content, bold, 23, 40, 795, "MONEVO");
                    writeText(content, regular, 10, 40, 777,
                            "Personal Finance Transaction Report");
                    writeText(content, regular, 9, 40, 760,
                            "Generated on: " + LocalDate.now());

                    float tableY = 720;

                    if (pageNumber == 0) {
                        writeText(content, bold, 11, 40, 735,
                                "Financial Summary");

                        writeText(content, regular, 10, 40, 700,
                                "Total Income: Rs. " +
                                        String.format(Locale.US, "%.2f", totalIncome));

                        writeText(content, regular, 10, 230, 700,
                                "Total Expenses: Rs. " +
                                        String.format(Locale.US, "%.2f", totalExpenses));

                        writeText(content, regular, 10, 430, 700,
                                "Balance: Rs. " +
                                        String.format(Locale.US, "%.2f", balance));

                        tableY = 660;
                    }

                    writeText(content, bold, 9, 40, tableY, "DATE");
                    writeText(content, bold, 9, 105, tableY, "TYPE");
                    writeText(content, bold, 9, 165, tableY, "CATEGORY");
                    writeText(content, bold, 9, 265, tableY, "DESCRIPTION");
                    writeText(content, bold, 9, 510, tableY, "AMOUNT");

                    float rowY = tableY - 22;

                    int start = pageNumber * 30;
                    int end = Math.min(start + 30, transactions.size());

                    if (transactions.isEmpty()) {
                        writeText(content, regular, 10, 40, rowY,
                                "No transactions recorded yet.");
                    }

                    for (int i = start; i < end; i++) {

                        Transaction t = transactions.get(i);

                        String date = t.getDate() == null
                                ? "-" : t.getDate().toString();

                        String type = t.getType() == null
                                ? "-" : t.getType();

                        String category = t.getCategory() == null
                                ? "-" : t.getCategory();

                        String description = t.getDescription() == null
                                || t.getDescription().isBlank()
                                ? "-" : t.getDescription();

                        writeText(content, regular, 8, 40, rowY,
                                truncate(date, 12));

                        writeText(content, regular, 8, 105, rowY,
                                truncate(type, 10));

                        writeText(content, regular, 8, 165, rowY,
                                truncate(category, 16));

                        writeText(content, regular, 8, 265, rowY,
                                truncate(description, 38));

                        writeText(content, regular, 8, 510, rowY,
                                String.format(Locale.US, "%.2f", t.getAmount()));

                        rowY -= 18;
                    }

                    writeText(content, regular, 8, 40, 25,
                            "Monevo - Page " + (pageNumber + 1) +
                                    " of " + pageCount);
                }
            }

            document.save(response.getOutputStream());
        }
    }

    private void writeText(
            PDPageContentStream content,
            PDType1Font font,
            float fontSize,
            float x,
            float y,
            String value
    ) throws IOException {

        content.beginText();
        content.setFont(font, fontSize);
        content.newLineAtOffset(x, y);
        content.showText(sanitize(value));
        content.endText();
    }

    private String sanitize(String value) {
        if (value == null) return "";

        return value.replace("₹", "Rs. ")
                .replaceAll("[^\\x20-\\x7E]", "?");
    }

    private String truncate(String value, int maxLength) {
        if (value == null) return "-";
        if (value.length() <= maxLength) return value;

        return value.substring(0, maxLength - 3) + "...";
    }
}
