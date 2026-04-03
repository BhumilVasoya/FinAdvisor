package com.example.FinAdvisor.entity;

import com.example.FinAdvisor.config.YearMonthConverter;
import jakarta.persistence.*;

import java.time.YearMonth;

@Entity
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    private String category;
    private Double amount;

    @Convert(converter = YearMonthConverter.class)
    private YearMonth month;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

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

    public YearMonth getMonth() {
        return month;
    }

    public void setMonth(YearMonth month) {
        this.month = month;
    }

    public Budget(Long id, User user, String category, Double amount, YearMonth month) {
        this.id = id;
        this.user = user;
        this.category = category;
        this.amount = amount;
        this.month = month;
    }

    public Budget() {
    }
}
