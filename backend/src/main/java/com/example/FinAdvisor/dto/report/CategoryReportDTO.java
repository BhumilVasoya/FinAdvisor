package com.example.FinAdvisor.dto.report;

public class CategoryReportDTO {
    private String category;
    private Double amount;
    private Double budget;

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Double getBudget() {
        return budget;
    }

    public void setBudget(Double budget) {
        this.budget = budget;
    }

    public CategoryReportDTO() {
    }

    public CategoryReportDTO(String category, Double amount, Double budget) {
        this.category = category;
        this.amount = amount;
        this.budget = budget;
    }
}
