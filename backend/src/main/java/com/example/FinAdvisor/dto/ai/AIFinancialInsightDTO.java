package com.example.FinAdvisor.dto.ai;

import java.util.List;

public class AIFinancialInsightDTO {

    private int healthScore;
    private List<String> savingTips;
    private List<String> reductionSuggestions;
    private List<String> budgetOptimization;
    private List<String> unusualSpendingAlerts;

    public int getHealthScore() {
        return healthScore;
    }

    public void setHealthScore(int healthScore) {
        this.healthScore = healthScore;
    }

    public List<String> getSavingTips() {
        return savingTips;
    }

    public void setSavingTips(List<String> savingTips) {
        this.savingTips = savingTips;
    }

    public List<String> getReductionSuggestions() {
        return reductionSuggestions;
    }

    public void setReductionSuggestions(List<String> reductionSuggestions) {
        this.reductionSuggestions = reductionSuggestions;
    }

    public List<String> getBudgetOptimization() {
        return budgetOptimization;
    }

    public void setBudgetOptimization(List<String> budgetOptimization) {
        this.budgetOptimization = budgetOptimization;
    }

    public List<String> getUnusualSpendingAlerts() {
        return unusualSpendingAlerts;
    }

    public void setUnusualSpendingAlerts(List<String> unusualSpendingAlerts) {
        this.unusualSpendingAlerts = unusualSpendingAlerts;
    }
}
