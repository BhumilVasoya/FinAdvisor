package com.example.FinAdvisor.service;

import com.example.FinAdvisor.dto.ai.AIFinancialInsightDTO;
import com.example.FinAdvisor.entity.Expense;
import com.example.FinAdvisor.entity.Income;
import com.example.FinAdvisor.entity.User;
import com.example.FinAdvisor.repository.ExpenseRepository;
import com.example.FinAdvisor.repository.IncomeRepository;
import com.example.FinAdvisor.repository.UserRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FinancialInsightService {

    private final ExpenseRepository expenseRepository;
    private final IncomeRepository incomeRepository;
    private final GeminiService geminiService;
    private final UserRepository userRepository;

    public FinancialInsightService(ExpenseRepository expenseRepository, IncomeRepository incomeRepository, GeminiService geminiService, UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.incomeRepository = incomeRepository;
        this.geminiService = geminiService;
        this.userRepository = userRepository;
    }

    private final ObjectMapper objectMapper = new ObjectMapper();


    public AIFinancialInsightDTO generateAIInsights(String userEmail) throws Exception {

        YearMonth month = YearMonth.now();
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();
        User user = userRepository.findByEmail(userEmail).orElseThrow(()->new RuntimeException("User Not Found"));

        List<Expense> expenses =
                expenseRepository.findByUserAndDateBetween(user, start, end);

        List<Income> incomes =
                incomeRepository.findByUserEmailAndDateBetween(userEmail, start, end);

        double totalExpense = expenses.stream()
                .mapToDouble(Expense::getAmount)
                .sum();

        double totalIncome = incomes.stream()
                .mapToDouble(Income::getAmount)
                .sum();

        // Category-wise totals
        Map<String, Double> categoryTotals = new HashMap<>();
        for (Expense e : expenses) {
            categoryTotals.put(
                    e.getCategory(),
                    categoryTotals.getOrDefault(e.getCategory(), 0.0) + e.getAmount()
            );
        }

        // 🔥 Build AI Prompt
        String prompt = buildPrompt(userEmail, totalIncome, totalExpense, categoryTotals);

        JsonNode aiResponse = geminiService.generateJsonResponse(prompt);

        return objectMapper.treeToValue(aiResponse, AIFinancialInsightDTO.class);
    }

    private String buildPrompt(String userEmail,
                               double income,
                               double expense,
                               Map<String, Double> categories) {

        return """
        You are a professional financial advisor AI.
        
        Analyze the following monthly financial data and provide:
        
        1. Financial health score (0-100)
        2. Personalized saving tips (3-5 points)
        3. Expense reduction recommendations
        4. Budget optimization suggestions
        5. Alerts for unusual spending
        
        Return strictly in JSON format like this:
        
        {
          "healthScore": 75,
          "savingTips": ["tip1","tip2"],
          "reductionSuggestions": ["suggestion1"],
          "budgetOptimization": ["opt1"],
          "unusualSpendingAlerts": ["alert1"]
        }
        
        User Financial Data:
        Total Income: """ + income + """
        Total Expense: """ + expense + """
        Category-wise Spending: """ + categories.toString() + """
        """;
    }
}
