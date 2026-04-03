package com.example.FinAdvisor.service;

import com.example.FinAdvisor.dto.ai.DateRange;
import com.example.FinAdvisor.dto.ai.IntentResult;
import com.example.FinAdvisor.entity.ChatSession;
import com.example.FinAdvisor.repository.ExpenseRepository;
import com.example.FinAdvisor.repository.IncomeRepository;
import com.example.FinAdvisor.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final IncomeRepository incomeRepository;
    private final ExpenseRepository expenseRepository;
    private final GeminiService geminiService;
    private final IntentDetectionService intentService;
    private final ConversationMemoryService memoryService;
    private final DateResolverService dateResolverService;
    private final UserRepository userRepository;

    public ChatService(IncomeRepository incomeRepository, ExpenseRepository expenseRepository, GeminiService geminiService, IntentDetectionService intentService, ConversationMemoryService memoryService, DateResolverService dateResolverService, UserRepository userRepository) {
        this.incomeRepository = incomeRepository;
        this.expenseRepository = expenseRepository;
        this.geminiService = geminiService;
        this.intentService = intentService;
        this.memoryService = memoryService;
        this.dateResolverService = dateResolverService;
        this.userRepository = userRepository;
    }

    public String processMessage(String message, String email) {

        ChatSession session =
                memoryService.getSession(email);

        memoryService.appendMessage(session, "User", message);

        if (session.isWaitingForPeriod()) {

            session.setWaitingForPeriod(false);

            IntentResult previous =
                    new IntentResult(session.getPendingIntent(),
                            message);

            return handleIntent(previous,
                    email,
                    session,
                    message);
        }
        memoryService.appendMessage(session, "User", message);

        if (session.isWaitingForPeriod()) {
            session.setWaitingForPeriod(false);
            IntentResult previous = new IntentResult(session.getPendingIntent(), message);
            return handleIntent(previous, email, session, message);
        }

        IntentResult intent = intentService.detectIntent(message);

        return handleIntent(intent, email, session, message);
    }

    private boolean isDataIntent(String intent) {
        return "summary".equals(intent) || "investment".equals(intent) || "savings".equals(intent);
    }

    private String handleIntent(IntentResult intent,
                                String email,
                                ChatSession session,
                                String userMessage) {

        DateRange range =
                dateResolverService.resolve(intent.getPeriod());



        if ("summary".equals(intent.getIntent())) {
            return generateSummary(email, range, userMessage);
        }

        if ("investment".equals(intent.getIntent())) {
            return generateInvestmentAdvice(email, range, userMessage);
        }

        if ("savings".equals(intent.getIntent())) {
            return generateSavingsAdvice(email, range, userMessage);
        }

        return geminiService.ask(userMessage);
    }

    private String generateSummary(String email,
                                   DateRange range,
                                   String question) {

        Double income =
                incomeRepository.getTotalIncomeDateBetween(
                        email,
                        range.getStart(),
                        range.getEnd());

        Double expense =
                expenseRepository.getTotalExpenseDateBetween(
                        email,
                        range.getStart(),
                        range.getEnd());

        Double savings = income - expense;

        String prompt = """
        User financial data:
        
        IMPORTANT:
        Only use the exact numbers provided below.
        Do NOT assume or generate additional income.
        If income is 0, clearly state income data is missing.
        Currency is Indian Rupees (INR).
        Always use ₹ symbol.
        if you want any data from user then you are free to ask that also remember that if user is giving your counter question answer that dont forgot what you asked him
        
        Period: %s to %s
        Income: %s
        Expense: %s
        Savings: %s
        
        User Question:
        %s
        
        Answer professionally.
        """.formatted(
                        range.getStart(),
                        range.getEnd(),
                        income,
                        expense,
                        savings,
                        question
                );

        return geminiService.ask(prompt);
    }

    private String generateInvestmentAdvice(String email,
                                            DateRange range,
                                            String question) {

        Double income =
                incomeRepository.getTotalIncomeDateBetween(
                        email,
                        range.getStart(),
                        range.getEnd());

        Double expense =
                expenseRepository.getTotalExpenseDateBetween(
                        email,
                        range.getStart(),
                        range.getEnd());

        Double savings = income - expense;

        String prompt = """
        You are a smart financial advisor for Indian users.
        if you want any data from user then you are free to ask that also remember that if user is giving your counter question answer that dont forgot what you asked him
        Always use ₹ symbol.
        User Data:
        Period: %s to %s
        Income: %s
        Expense: %s
        Savings: %s
        
        User Question:
        %s
        
        If investment amount not specified,
        ask user how much they want to invest.
        Otherwise suggest suitable plans.
        """.formatted(
                        range.getStart(),
                        range.getEnd(),
                        income,
                        expense,
                        savings,
                        question
                );

        return geminiService.ask(prompt);
    }

    private String generateSavingsAdvice(String email,
                                         DateRange range,
                                         String question) {

        Double income =
                incomeRepository.getTotalIncomeDateBetween(
                        email,
                        range.getStart(),
                        range.getEnd());

        Double expense =
                expenseRepository.getTotalExpenseDateBetween(
                        email,
                        range.getStart(),
                        range.getEnd());

        Double savings = income - expense;

        String prompt = """
        You are a financial advisor for indian users.
        if you want any data from user then you are free to ask that also remember that if user is giving your counter question answer that dont forgot what you asked him
        Always use ₹ symbol.
        User Data:
        Period: %s to %s
        Income: %s
        Expense: %s
        Savings: %s
        
        User Question:
        %s
        
        Provide savings improvement advice.
        """.formatted(
                        range.getStart(),
                        range.getEnd(),
                        income,
                        expense,
                        savings,
                        question
                );

        return geminiService.ask(prompt);
    }
}
