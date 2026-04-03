package com.example.FinAdvisor.service;

import com.example.FinAdvisor.dto.report.CategoryReportDTO;
import com.example.FinAdvisor.dto.report.MonthlyFinancialReportDTO;
import com.example.FinAdvisor.dto.report.TrendDTO;
import com.example.FinAdvisor.entity.Expense;
import com.example.FinAdvisor.entity.Budget;
import com.example.FinAdvisor.entity.User;
import com.example.FinAdvisor.exception.UserNotFoundException;
import com.example.FinAdvisor.repository.BudgetRepository;
import com.example.FinAdvisor.repository.ExpenseRepository;
import com.example.FinAdvisor.repository.IncomeRepository;
import com.example.FinAdvisor.repository.UserRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import com.lowagie.text.pdf.draw.LineSeparator;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;
import com.lowagie.text.Rectangle;
import java.awt.Color;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final IncomeRepository incomeRepo;
    private final ExpenseRepository expenseRepo;
    private final BudgetRepository budgetRepo;
    private final UserRepository userRepo;

    public ReportService(IncomeRepository incomeRepository, ExpenseRepository expenseRepository,
            BudgetRepository budgetRepository, UserRepository userRepository) {
        this.incomeRepo = incomeRepository;
        this.expenseRepo = expenseRepository;
        this.budgetRepo = budgetRepository;
        this.userRepo = userRepository;
    }

    public List<CategoryReportDTO> getCategoryWiseReport(String email, LocalDate date) {
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        LocalDate start = date.withDayOfMonth(1);
        LocalDate end = date.withDayOfMonth(date.lengthOfMonth());
        YearMonth currentMonth = YearMonth.from(date);

        List<Expense> expenses = expenseRepo.findByUserAndDateBetween(user, start, end);

        Map<String, Double> categoryTotals = expenses.stream()
                .collect(Collectors.groupingBy(Expense::getCategory, Collectors.summingDouble(Expense::getAmount)));

        return categoryTotals.entrySet().stream().map(entry -> {
            // Normalize category to lowercase for consistent budget matching
            String cat = entry.getKey().toLowerCase();
            Double budgetLimit = budgetRepo.findByUserEmailAndCategoryAndMonth(email, cat, currentMonth)
                    .map(Budget::getAmount)
                    .orElse(0.0);

            if (budgetLimit == 0.0) {
                budgetLimit = budgetRepo.findByUserEmailAndCategoryOrderByMonthDesc(email, cat)
                        .stream().findFirst().map(Budget::getAmount).orElse(0.0);
            }

            return new CategoryReportDTO(entry.getKey(), entry.getValue(), budgetLimit);
        }).collect(Collectors.toList());
    }

    public List<TrendDTO> getIncomeVsExpenseTrend(String email, int months) {
        List<TrendDTO> trends = new ArrayList<>();
        for (int i = months - 1; i >= 0; i--) {
            LocalDate target = LocalDate.now().minusMonths(i);
            LocalDate start = target.withDayOfMonth(1);
            LocalDate end = target.withDayOfMonth(target.lengthOfMonth());

            Double totalIncome = incomeRepo.getTotalIncomeDateBetween(email, start, end);
            Double totalExpense = expenseRepo.getTotalExpenseDateBetween(email, start, end);

            trends.add(new TrendDTO(target.getMonth().toString(), totalIncome, totalExpense));
        }
        return trends;
    }

    public void generatePdfReport(String email, LocalDate date, HttpServletResponse response) throws Exception {
        List<CategoryReportDTO> reports = getCategoryWiseReport(email, date);

        // Business Logic
        LocalDate start = date.withDayOfMonth(1);
        LocalDate end = date.withDayOfMonth(date.lengthOfMonth());
        Double totalIncome = Objects.requireNonNullElse(incomeRepo.getTotalIncomeDateBetween(email, start, end), 0.0);
        Double totalExpense = Objects.requireNonNullElse(expenseRepo.getTotalExpenseDateBetween(email, start, end),
                0.0);
        Double netSavings = totalIncome - totalExpense;

        Document document = new Document(PageSize.A4, 45, 45, 50, 50);
        PdfWriter writer = PdfWriter.getInstance(document, response.getOutputStream());
        document.open();

        // --- BRAND COLORS ---
        Color primaryIndigo = new Color(99, 102, 241); // Your brand purple
        Color textMain = new Color(51, 65, 85); // Dark slate
        Color textSecondary = new Color(100, 116, 139); // Light slate
        Color borderSlate = new Color(241, 245, 249);
        Color background = new Color(255, 255, 255);

        // --- MODERN FONTS ---
        Font brandFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, textMain);
        Font dateFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, primaryIndigo);
        Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, textSecondary);
        Font valueFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, textMain);
        Font tableHeaderFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, textSecondary);
        Font tableRowFont = FontFactory.getFont(FontFactory.HELVETICA, 10, textMain);

        // --- 1. HEADER WITH LOGO ---
        PdfPTable headerTable = new PdfPTable(2);
        headerTable.setWidthPercentage(100);

        // Brand Side (Logo + Name)
        PdfPCell brandCell = new PdfPCell();
        brandCell.setBorder(Rectangle.NO_BORDER);

        PdfPCell titleCell = new PdfPCell();
        titleCell.setBorder(Rectangle.NO_BORDER);
        // Add logo chunk here if needed
        titleCell.addElement(
                new Phrase("FinAdvisor", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 26, primaryIndigo)));
        headerTable.addCell(titleCell);

        // Date Side
        PdfPCell dateCell = new PdfPCell(new Phrase(date.getMonth() + " " + date.getYear(),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, primaryIndigo)));
        dateCell.setBorder(Rectangle.NO_BORDER);
        dateCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        dateCell.setVerticalAlignment(Element.ALIGN_BOTTOM);
        headerTable.addCell(dateCell);

        // Subtle line
        PdfPCell lineCell = new PdfPCell();
        lineCell.setColspan(2);
        lineCell.setFixedHeight(2f);
        lineCell.setBorder(Rectangle.BOTTOM);
        lineCell.setBorderWidth(2.5f);
        lineCell.setBorderColor(textMain);
        headerTable.addCell(lineCell);

        document.add(headerTable);
        document.add(new Paragraph(" "));
        document.add(new Paragraph(" ")); // Adds necessary whitespace below the line document.add(new Chunk(ls));
        document.add(new Paragraph(" "));

        // --- 2. EXECUTIVE SUMMARY (CLEAN LAYOUT) ---
        PdfPTable summary = new PdfPTable(3);
        summary.setWidthPercentage(100);
        summary.setSpacingBefore(25f);
        summary.setSpacingAfter(25f);

        PdfPTable statsGrid = new PdfPTable(3);
        statsGrid.setWidthPercentage(100);
        statsGrid.setSpacingBefore(20f);
        statsGrid.setSpacingAfter(20f);

        addRoundedStatBox(statsGrid, "TOTAL INCOME", totalIncome, new Color(16, 185, 129), writer);
        addRoundedStatBox(statsGrid, "TOTAL EXPENSES", totalExpense, new Color(239, 68, 68), writer);
        addRoundedStatBox(statsGrid, "NET SAVINGS", netSavings, primaryIndigo, writer);

        document.add(statsGrid);
        document.add(summary);

        // --- 3. CATEGORY ANALYSIS TABLE ---
        document.add(new Paragraph("CATEGORY ANALYSIS", labelFont));
        document.add(new Paragraph(" "));

        PdfPTable table = new PdfPTable(4);
        table.setWidthPercentage(100);
        table.setWidths(new float[] { 4, 2, 2, 2.5f });

        // Table Headers
        String[] headers = { "CATEGORY", "SPENT", "BUDGET", "STATUS" };
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, tableHeaderFont));
            cell.setBorder(Rectangle.BOTTOM);
            cell.setBorderWidth(0.5f);
            cell.setBorderColor(borderSlate);
            cell.setPaddingBottom(8);
            table.addCell(cell);
        }

        // Table Rows
        // Inside your reports loop
        for (CategoryReportDTO r : reports) {
            boolean exceeded = r.getAmount() > r.getBudget();

            // 1. Existing Columns (Category, Spent, Budget)
            table.addCell(createRowCell(r.getCategory(), tableRowFont, borderSlate));
            table.addCell(createRowCell("₹" + String.format("%.2f", r.getAmount()), tableRowFont, borderSlate));
            table.addCell(createRowCell("₹" + String.format("%.2f", r.getBudget()),
                    FontFactory.getFont(FontFactory.HELVETICA, 10, textSecondary), borderSlate));

            // 2. Improved Status Column (The Pill Badge)
            PdfPCell statusCell = new PdfPCell();
            statusCell.setBorder(Rectangle.BOTTOM);
            statusCell.setBorderWidth(0.5f);
            statusCell.setBorderColor(borderSlate);
            statusCell.setPaddingTop(10);
            statusCell.setPaddingBottom(10);
            statusCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
            statusCell.setHorizontalAlignment(Element.ALIGN_LEFT); // Aligns the badge to the right

            // Create the Badge Text
            String statusText = exceeded ? "EXCEEDED" : "ON TRACK";
            Color badgeBg = exceeded ? new Color(254, 242, 242) : new Color(236, 253, 245); // Soft Red / Soft Green
            Color badgeText = exceeded ? new Color(220, 38, 38) : new Color(5, 150, 105); // Bold Red / Bold Green

            Font badgeFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, badgeText);

            // Draw the rounded badge using a nested table for perfect padding
            PdfPTable badgeTable = new PdfPTable(1);
            badgeTable.setTotalWidth(70);
            badgeTable.setLockedWidth(true);
            badgeTable.setHorizontalAlignment(Element.ALIGN_LEFT);

            PdfPCell badgeInnerCell = new PdfPCell(new Phrase(statusText, badgeFont));
            badgeInnerCell.setBackgroundColor(badgeBg);
            badgeInnerCell.setBorder(Rectangle.NO_BORDER);
            badgeInnerCell.setPaddingTop(4);
            badgeInnerCell.setPaddingBottom(4);
            badgeInnerCell.setHorizontalAlignment(Element.ALIGN_CENTER);

            // This event rounds the badge corners specifically
            badgeInnerCell.setCellEvent(new PdfPCellEvent() {
                @Override
                public void cellLayout(PdfPCell cell, Rectangle position, PdfContentByte[] canvases) {
                    PdfContentByte cb = canvases[PdfPTable.BACKGROUNDCANVAS];
                    cb.roundRectangle(position.getLeft(), position.getBottom(),
                            position.getWidth(), position.getHeight(), 8);
                    cb.setColorFill(badgeBg);
                    cb.fill();
                }
            });

            badgeTable.addCell(badgeInnerCell);
            statusCell.addElement(badgeTable);
            table.addCell(statusCell);
        }

        document.add(table);
        document.close();
    }

    private void addRoundedStatBox(PdfPTable table, String label, Double value, Color color, PdfWriter writer) {
        PdfPCell cell = new PdfPCell();
        cell.setPadding(15);
        cell.setBorder(Rectangle.NO_BORDER); // Hide default border

        // This event draws the rounded background
        cell.setCellEvent(new PdfPCellEvent() {
            @Override
            public void cellLayout(PdfPCell cell, Rectangle position, PdfContentByte[] canvases) {
                PdfContentByte cb = canvases[PdfPTable.LINECANVAS];
                cb.roundRectangle(position.getLeft() + 2, position.getBottom() + 2,
                        position.getWidth() - 4, position.getHeight() - 4, 10); // 10 is radius
                cb.setLineWidth(1f);
                cb.setRGBColorStroke(226, 232, 240); // --border-color
                cb.stroke();
            }
        });

        Paragraph pLabel = new Paragraph(label,
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, new Color(100, 116, 139)));
        pLabel.setSpacingAfter(5);
        cell.addElement(pLabel);

        Font vFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, color);
        cell.addElement(new Paragraph("₹" + String.format("%.2f", value), vFont));

        table.addCell(cell);
    }

    // Helper for the top summary stats
    // private void addSummaryItem(PdfPTable table, String label, Double value,
    // Color valColor, Font vFont, Font lFont) {
    // PdfPCell cell = new PdfPCell();
    // cell.setBorder(Rectangle.NO_BORDER);
    //
    // Paragraph pLabel = new Paragraph(label, lFont);
    // pLabel.setSpacingAfter(4);
    // cell.addElement(pLabel);
    //
    // Font colorFont = new Font(vFont);
    // colorFont.setColor(valColor);
    // cell.addElement(new Paragraph("₹" + String.format("%.2f", value),
    // colorFont));
    //
    // table.addCell(cell);
    // }

    // Helper for clean table rows
    private PdfPCell createRowCell(String text, Font font, Color borderColor) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderWidth(0.5f);
        cell.setBorderColor(borderColor);
        cell.setPaddingTop(12);
        cell.setPaddingBottom(12);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return cell;
    }

    public String generateCsvReport(String email, LocalDate date) {
        List<CategoryReportDTO> reports = getCategoryWiseReport(email, date);

        StringBuilder csv = new StringBuilder();

        csv.append("Category,Amount Spent (INR),Budget Limit (INR),Usage Percentage\n");

        for (CategoryReportDTO r : reports) {
            double usage = (r.getBudget() > 0) ? (r.getAmount() / r.getBudget()) * 100 : 0.0;

            csv.append(r.getCategory()).append(",")
                    .append(String.format("%.2f", r.getAmount())).append(",")
                    .append(String.format("%.2f", r.getBudget())).append(",")
                    .append(String.format("%.2f%%", usage)).append("\n");
        }

        return csv.toString();
    }

    public MonthlyFinancialReportDTO getMonthlySummary(String email, LocalDate date) {
        LocalDate start = date.withDayOfMonth(1);
        LocalDate end = date.withDayOfMonth(date.lengthOfMonth());

        Double income = incomeRepo.getTotalIncomeDateBetween(email, start, end);
        Double expense = expenseRepo.getTotalExpenseDateBetween(email, start, end);

        income = (income == null) ? 0.0 : income;
        expense = (expense == null) ? 0.0 : expense;

        Double savings = income - expense;
        Double savingsPercent = (income > 0) ? (savings / income) * 100 : 0.0;

        List<CategoryReportDTO> breakdown = getCategoryWiseReport(email, date);

        return new MonthlyFinancialReportDTO(
                date.getMonth().toString() + " " + date.getYear(),
                income,
                expense,
                savings,
                savingsPercent,
                breakdown);
    }
}
