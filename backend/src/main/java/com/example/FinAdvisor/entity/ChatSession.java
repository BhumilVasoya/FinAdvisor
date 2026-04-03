package com.example.FinAdvisor.entity;

import jakarta.persistence.*;

@Entity
public class ChatSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userEmail;

    @Column(length = 2000)
    private String conversationHistory;

    private boolean waitingForPeriod;

    @Column(length = 1000)
    private String pendingIntent;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getConversationHistory() {
        return conversationHistory;
    }

    public void setConversationHistory(String conversationHistory) {
        this.conversationHistory = conversationHistory;
    }

    public boolean isWaitingForPeriod() {
        return waitingForPeriod;
    }

    public void setWaitingForPeriod(boolean waitingForPeriod) {
        this.waitingForPeriod = waitingForPeriod;
    }

    public String getPendingIntent() {
        return pendingIntent;
    }

    public void setPendingIntent(String pendingIntent) {
        this.pendingIntent = pendingIntent;
    }

    public ChatSession() {
    }

    public ChatSession(Long id, String userEmail, String conversationHistory, boolean waitingForPeriod, String pendingIntent) {
        this.id = id;
        this.userEmail = userEmail;
        this.conversationHistory = conversationHistory;
        this.waitingForPeriod = waitingForPeriod;
        this.pendingIntent = pendingIntent;
    }
}
