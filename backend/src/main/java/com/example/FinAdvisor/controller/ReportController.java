package com.example.FinAdvisor.controller;

import com.example.FinAdvisor.dto.report.MonthlyFinancialReportDTO;
import com.example.FinAdvisor.dto.report.TrendDTO;
import com.example.FinAdvisor.service.ReportService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/report")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/download/pdf")
    public void downloadPdf(Authentication auth, @RequestParam LocalDate date, HttpServletResponse response) throws Exception {
        response.setContentType("application/pdf");
        String headerKey = "Content-Disposition";
        String headerValue = "attachment; filename=FinAdvisor_Report_" + date + ".pdf";
        response.setHeader(headerKey, headerValue);

        reportService.generatePdfReport(auth.getName(), date, response);
    }

    @GetMapping("/download/csv")
    public ResponseEntity<byte[]> downloadCsv(Authentication auth, @RequestParam LocalDate date) {
        String csvData = reportService.generateCsvReport(auth.getName(), date);
        byte[] content = csvData.getBytes();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDispositionFormData("attachment", "FinAdvisor_Report_" + date + ".csv");
        headers.setContentType(MediaType.parseMediaType("text/csv"));

        return new ResponseEntity<>(content, headers, HttpStatus.OK);
    }

    @GetMapping("/monthly-summary")
    public MonthlyFinancialReportDTO getMonthlySummary(Authentication auth, @RequestParam String date) {
        return reportService.getMonthlySummary(auth.getName(), LocalDate.parse(date));
    }

    @GetMapping("/income-expense-trend")
    public List<TrendDTO> getIncomeVsExpenseTrend(Authentication auth, @RequestParam(defaultValue = "6") int months) {
        int safeMonths = Math.min(Math.max(months, 1), 24);
        return reportService.getIncomeVsExpenseTrend(auth.getName(), safeMonths);
    }
}
