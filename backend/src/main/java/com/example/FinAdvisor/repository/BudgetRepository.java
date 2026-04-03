package com.example.FinAdvisor.repository;

import com.example.FinAdvisor.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    Optional<Budget> findByUserEmailAndCategoryAndMonth(
            String userEmail,
            String category,
            YearMonth month
    );

    List<Budget> findByUserEmailAndMonth(String userEmail, YearMonth month);

    List<Budget> findByUserEmailAndCategoryOrderByMonthDesc(String userEmail, String category);
}
