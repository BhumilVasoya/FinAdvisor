package com.example.FinAdvisor.service;

import com.example.FinAdvisor.dto.budget.BudgetRequestDTO;
import com.example.FinAdvisor.entity.Budget;
import com.example.FinAdvisor.entity.Expense;
import com.example.FinAdvisor.entity.User;
import com.example.FinAdvisor.exception.UserNotFoundException;
import com.example.FinAdvisor.repository.BudgetRepository;
import com.example.FinAdvisor.repository.ExpenseRepository;
import com.example.FinAdvisor.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class BudgetService {

        private final BudgetRepository budgetRepository;
        private final ExpenseRepository expenseRepository;
        private final UserRepository userRepository;

        public BudgetService(BudgetRepository budgetRepository, ExpenseRepository expenseRepository,
                        UserRepository userRepository) {
                this.budgetRepository = budgetRepository;
                this.expenseRepository = expenseRepository;
                this.userRepository = userRepository;
        }

        public Budget setBudget(String email, BudgetRequestDTO dto) {

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

                // Normalize category to lowercase for consistent matching
                if (dto.getCategory() != null) {
                        dto.setCategory(dto.getCategory().toLowerCase());
                }

                YearMonth currentMonth = YearMonth.now();

                Optional<Budget> existing = budgetRepository
                                .findByUserEmailAndCategoryAndMonth(
                                                email,
                                                dto.getCategory(),
                                                currentMonth);

                if (existing.isPresent()) {
                        Budget budget = existing.get();
                        budget.setAmount(dto.getAmount());
                        return budgetRepository.save(budget);
                }

                Budget newBudget = new Budget();
                newBudget.setAmount(dto.getAmount());
                newBudget.setCategory(dto.getCategory());
                newBudget.setMonth(currentMonth);
                newBudget.setUser(user);

                return budgetRepository.save(newBudget);
        }

        public Budget getBudgetForMonth(String userEmail, String category, YearMonth month) {

                User user = userRepository.findByEmail(userEmail).orElseThrow(
                                () -> new UserNotFoundException("User not found with email: " + userEmail));
                Optional<Budget> budget = budgetRepository
                                .findByUserEmailAndCategoryAndMonth(userEmail, category, month);

                if (budget.isPresent())
                        return budget.get();

                List<Budget> previous = budgetRepository
                                .findByUserEmailAndCategoryOrderByMonthDesc(userEmail, category);

                if (!previous.isEmpty()) {
                        Budget last = previous.get(0);

                        Budget carried = new Budget();
                        carried.setUser(user);
                        carried.setCategory(category);
                        carried.setAmount(last.getAmount());
                        carried.setMonth(month);

                        return budgetRepository.save(carried);
                }

                return null;
        }

        public Map<String, Object> getBudgetStatus(String userEmail, String category) {

                YearMonth currentMonth = YearMonth.now();
                Budget budget = getBudgetForMonth(userEmail, category, currentMonth);

                User user = userRepository.findByEmail(userEmail)
                                .orElseThrow(() -> new RuntimeException("User Not Found"));

                if (budget == null)
                        return Map.of("message", "No budget set");

                LocalDate start = currentMonth.atDay(1);
                LocalDate end = currentMonth.atEndOfMonth();

                List<Expense> expenses = expenseRepository
                                .findByUserAndCategoryIgnoreCaseAndDateBetween(
                                                user,
                                                category,
                                                start,
                                                end);

                double spent = expenses.stream()
                                .mapToDouble(Expense::getAmount)
                                .sum();

                double remaining = budget.getAmount() - spent;

                boolean exceeded = spent > budget.getAmount();

                return Map.of(
                                "budget", budget.getAmount(),
                                "spent", spent,
                                "remaining", remaining,
                                "exceeded", exceeded);
        }

        public Map<String, Double> getBudgetVsActual(String userEmail, String category) {

                YearMonth currentMonth = YearMonth.now();
                Budget budget = getBudgetForMonth(userEmail, category, currentMonth);

                User user = userRepository.findByEmail(userEmail)
                                .orElseThrow(() -> new RuntimeException("User Not Found"));

                if (budget == null)
                        return Map.of();

                LocalDate start = currentMonth.atDay(1);
                LocalDate end = currentMonth.atEndOfMonth();

                double spent = expenseRepository
                                .findByUserAndCategoryIgnoreCaseAndDateBetween(
                                                user,
                                                category,
                                                start,
                                                end)
                                .stream()
                                .mapToDouble(Expense::getAmount)
                                .sum();

                return Map.of(
                                "budget", budget.getAmount(),
                                "actual", spent);
        }
}
