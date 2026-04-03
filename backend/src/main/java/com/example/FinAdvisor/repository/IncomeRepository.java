package com.example.FinAdvisor.repository;

import com.example.FinAdvisor.entity.Income;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface IncomeRepository extends JpaRepository<Income, Long> {
    List<Income> findByUserEmail(String userEmail);

    List<Income> findByUserEmailAndDateBetween(
            String email,
            LocalDate startDate,
            LocalDate endDate
    );

    @Query("""
        SELECT COALESCE(SUM(i.amount), 0)
        FROM Income i
        WHERE i.user.email = :email
        AND i.date BETWEEN :startDate AND :endDate
    """)
    Double getTotalIncomeDateBetween(
            @Param("email") String email,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
    SELECT COALESCE(SUM(i.amount), 0)
    FROM Income i
    WHERE i.user.email = :email
""")
    Double getTotalIncome(@Param("email") String email);


}

