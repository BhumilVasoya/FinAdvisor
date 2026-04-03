package com.example.FinAdvisor.controller;

import com.example.FinAdvisor.dto.expense.ExpenseRequest;
import com.example.FinAdvisor.service.ExpenseService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public ResponseEntity<?> addExpense(Authentication authentication, @RequestBody ExpenseRequest request) {
        return ResponseEntity.ok(expenseService.addExpense(authentication.getName(), request));
    }

    @GetMapping
    public ResponseEntity<?> getAllExpenses(Authentication authentication) {
        return ResponseEntity.ok(expenseService.getAllExpenses(authentication.getName()));
    }

    @GetMapping("/byCategory")
    public ResponseEntity<?> byCategory(
            Authentication authentication,
            @RequestParam(required = false) String category) {
        if (category != null) {
            category = category.toLowerCase();
        }
        return ResponseEntity.ok(
                expenseService.getExpensesByCategory(
                        authentication.getName(),
                        category
                )
        );
    }

    @GetMapping("/byDate")
    public ResponseEntity<?> byDate(
            Authentication authentication,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate
    ){
        return ResponseEntity.ok(
                expenseService.getExpensesByDate(authentication.getName(), startDate, endDate)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateExpense(@PathVariable Long id,
                                           Authentication authentication,
                                           @RequestBody ExpenseRequest request) {
        return ResponseEntity.ok(expenseService.updateExpense(id, authentication.getName(), request));

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteExpense(@PathVariable Long id, Authentication authentication) {
        expenseService.deleteExpense(id, authentication.getName());
        return ResponseEntity.ok("Expense deleted successfully");
    }

    @GetMapping("/byCategoryAndDate")
    public ResponseEntity<?> byCategoryAndDate(
            Authentication authentication,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @RequestParam(required = false) String category
    ){
        return ResponseEntity.ok(
                expenseService.getExpenseByCategoryAndDate(authentication.getName(),startDate,endDate,category)
                );
    }
}
