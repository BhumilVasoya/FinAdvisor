package com.example.FinAdvisor.repository;

import com.example.FinAdvisor.entity.Expense;
import com.example.FinAdvisor.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

        Expense findById(long id);

        List<Expense> findByUser(User user);

        List<Expense> findByUserAndDateBetween(
                        User user,
                        LocalDate start,
                        LocalDate end);

        List<Expense> findByUserAndCategoryIgnoreCase(
                        User user,
                        String category);

        List<Expense> findByUserAndCategoryIgnoreCaseAndDateBetween(
                        User user,
                        String category,
                        LocalDate start,
                        LocalDate end);

        @Query("""
                            SELECT COALESCE(SUM(e.amount), 0)
                            FROM Expense e
                            WHERE e.user.email = :email
                            AND e.date BETWEEN :startDate AND :endDate
                        """)
        Double getTotalExpenseDateBetween(
                        @Param("email") String email,
                        @Param("startDate") LocalDate startDate,
                        @Param("endDate") LocalDate endDate);
}
