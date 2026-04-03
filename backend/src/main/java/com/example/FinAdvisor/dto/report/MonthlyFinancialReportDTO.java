package com.example.FinAdvisor.dto.report;

import java.util.List;

public class MonthlyFinancialReportDTO {
    private String monthName;
    private Double totalIncome;
    private Double totalExpenses;
    private Double netSavings;
    private Double savingsPercentage;
    private List<CategoryReportDTO> categoryBreakdown;

    public String getMonthName() {
        return monthName;
    }

    public void setMonthName(String monthName) {
        this.monthName = monthName;
    }

    public Double getTotalIncome() {
        return totalIncome;
    }

    public void setTotalIncome(Double totalIncome) {
        this.totalIncome = totalIncome;
    }

    public Double getTotalExpenses() {
        return totalExpenses;
    }

    public void setTotalExpenses(Double totalExpenses) {
        this.totalExpenses = totalExpenses;
    }

    public Double getNetSavings() {
        return netSavings;
    }

    public void setNetSavings(Double netSavings) {
        this.netSavings = netSavings;
    }

    public Double getSavingsPercentage() {
        return savingsPercentage;
    }

    public void setSavingsPercentage(Double savingsPercentage) {
        this.savingsPercentage = savingsPercentage;
    }

    public List<CategoryReportDTO> getCategoryBreakdown() {
        return categoryBreakdown;
    }

    public void setCategoryBreakdown(List<CategoryReportDTO> categoryBreakdown) {
        this.categoryBreakdown = categoryBreakdown;
    }

    public MonthlyFinancialReportDTO(String monthName, Double totalIncome, Double totalExpenses, Double netSavings, Double savingsPercentage, List<CategoryReportDTO> categoryBreakdown) {
        this.monthName = monthName;
        this.totalIncome = totalIncome;
        this.totalExpenses = totalExpenses;
        this.netSavings = netSavings;
        this.savingsPercentage = savingsPercentage;
        this.categoryBreakdown = categoryBreakdown;
    }

    public MonthlyFinancialReportDTO() {
    }
}
