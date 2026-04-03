package com.example.FinAdvisor.controller;

import com.example.FinAdvisor.dto.budget.BudgetRequestDTO;
import com.example.FinAdvisor.entity.Budget;
import com.example.FinAdvisor.service.BudgetService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/budget")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    // POST /api/budget/set
    @PostMapping("/set")
    public ResponseEntity<Budget> setBudget(
            Authentication authentication,
            @RequestBody BudgetRequestDTO dto) {
        Budget saved = budgetService.setBudget(authentication.getName(), dto);
        return ResponseEntity.ok(saved);
    }

    // GET /api/budget/status?category=food
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus(
            Authentication authentication,
            @RequestParam String category) {
        Map<String, Object> result = budgetService.getBudgetStatus(authentication.getName(), category);
        return ResponseEntity.ok(result);
    }

    // GET /api/budget/compare?category=food
    @GetMapping("/compare")
    public ResponseEntity<Map<String, Double>> compare(
            Authentication authentication,
            @RequestParam String category) {
        Map<String, Double> result = budgetService.getBudgetVsActual(authentication.getName(), category);
        if (result == null || result.isEmpty()) {
            return ResponseEntity.ok(Map.of());
        }
        return ResponseEntity.ok(result);
    }
}
