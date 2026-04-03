package com.example.FinAdvisor.dto.ai;

public class IntentResult {
    private String intent;
    private String period;

    public String getIntent() {
        return intent;
    }

    public void setIntent(String intent) {
        this.intent = intent;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public IntentResult(String intent, String period) {
        this.intent = intent;
        this.period = period;
    }

    public IntentResult() {
    }
}
