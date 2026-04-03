package com.example.FinAdvisor.service;

import com.example.FinAdvisor.dto.expense.ExpenseRequest;
import com.example.FinAdvisor.dto.expense.ExpenseResponse;
import com.example.FinAdvisor.entity.Expense;
import com.example.FinAdvisor.entity.User;
import com.example.FinAdvisor.exception.ResourceNotFoundException;
import com.example.FinAdvisor.exception.UnauthorizedException;
import com.example.FinAdvisor.exception.UserNotFoundException;
import com.example.FinAdvisor.repository.ExpenseRepository;
import com.example.FinAdvisor.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {

        private final ExpenseRepository expenseRepository;
        private final UserRepository userRepository;

        public ExpenseService(ExpenseRepository expenseRepository,
                        UserRepository userRepository) {
                this.expenseRepository = expenseRepository;
                this.userRepository = userRepository;
        }

        public Expense addExpense(String email, ExpenseRequest expenseRequest) {

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

                Expense expense = new Expense();
                expense.setAmount(expenseRequest.getAmount());
                expense.setCategory(expenseRequest.getCategory());
                expense.setDescription(expenseRequest.getDescription());
                expense.setDate(expenseRequest.getDate());
                expense.setUser(user);

                return expenseRepository.save(expense);
        }

        public List<ExpenseResponse> getAllExpenses(String email) {

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

                return expenseRepository.findByUser(user)
                                .stream()
                                .map(this::mapToDTO)
                                .toList();
        }

        public List<ExpenseResponse> getExpensesByDate(String email,
                        LocalDate start,
                        LocalDate end) {

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

                return expenseRepository.findByUserAndDateBetween(user, start, end)
                                .stream()
                                .map(this::mapToDTO)
                                .toList();
        }

        public List<ExpenseResponse> getExpensesByCategory(String email,
                        String category) {

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

                return expenseRepository
                                .findByUserAndCategoryIgnoreCase(user, category)
                                .stream()
                                .map(this::mapToDTO)
                                .toList();
        }

        public ExpenseResponse updateExpense(Long id,
                        String email,
                        ExpenseRequest expenseRequest) {

                Expense expense = expenseRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));

                if (!expense.getUser().getEmail().equals(email)) {
                        throw new UnauthorizedException("You are not allowed to delete this income");
                }

                expense.setCategory(expenseRequest.getCategory());
                expense.setDescription(expenseRequest.getDescription());
                expense.setAmount(expenseRequest.getAmount());
                expense.setDate(expenseRequest.getDate());

                return mapToDTO(expenseRepository.save(expense));
        }

        public void deleteExpense(Long id, String email) {

                Expense expense = expenseRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Expense not found with id: " + id));

                if (!expense.getUser().getEmail().equals(email)) {
                        throw new UnauthorizedException("You are not allowed to delete this income");
                }

                expenseRepository.delete(expense);
        }

        public List<ExpenseResponse> getExpenseByCategoryAndDate(String email, LocalDate start, LocalDate end,
                        String category) {
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
                if (category != null) {
                        category = category.toLowerCase();
                }
                return expenseRepository.findByUserAndCategoryIgnoreCaseAndDateBetween(user, category, start, end)
                                .stream()
                                .map(this::mapToDTO)
                                .toList();
        }

        private ExpenseResponse mapToDTO(Expense expense) {
                ExpenseResponse dto = new ExpenseResponse();
                dto.setId(expense.getId());
                dto.setCategory(expense.getCategory());
                dto.setAmount(expense.getAmount());
                dto.setDate(expense.getDate());
                dto.setDescription(expense.getDescription());
                return dto;
        }

}
