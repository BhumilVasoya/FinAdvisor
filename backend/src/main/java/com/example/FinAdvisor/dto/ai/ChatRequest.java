package com.example.FinAdvisor.dto.ai;

public class ChatRequest {
    private String message;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public ChatRequest(String message) {
        this.message = message;
    }

    public ChatRequest() {
    }
}
