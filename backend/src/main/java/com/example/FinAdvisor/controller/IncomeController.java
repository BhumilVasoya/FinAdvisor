package com.example.FinAdvisor.controller;

import com.example.FinAdvisor.dto.income.IncomeRequest;
import com.example.FinAdvisor.service.IncomeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/incomes")
public class IncomeController {

    private final IncomeService incomeService;
    public IncomeController(IncomeService incomeService) {
        this.incomeService = incomeService;
    }

    @PostMapping
    public ResponseEntity<?> addIncome(
            Authentication authentication,
            @RequestBody IncomeRequest request) {
        return ResponseEntity.ok(
                incomeService.addIncome(authentication.getName(), request)
        );
    }

    @GetMapping
    public ResponseEntity<?> getAllIncome(Authentication authentication) {
        return ResponseEntity.ok(
                incomeService.getIncomes(authentication.getName())
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateIncome(
            @PathVariable Long id,
            Authentication authentication,
            @RequestBody IncomeRequest request
    ){
        return ResponseEntity.ok(incomeService.updateIncome(id, authentication.getName(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteIncome(
            @PathVariable Long id,
            Authentication authentication
    ){
        incomeService.deleteIncome(id, authentication.getName());
        return ResponseEntity.ok("Income deleted successfully");
    }

    @GetMapping("/byDate")
    public ResponseEntity<?> filterExpenses(
            Authentication authentication,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return ResponseEntity.ok(
                incomeService.getIncomesByDate(
                        authentication.getName(),
                        startDate,
                        endDate
                )
        );
    }
}
