package com.example.FinAdvisor.service;

import com.example.FinAdvisor.dto.expense.ExpenseRequest;
import com.example.FinAdvisor.dto.income.IncomeRequest;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Map;

@Service
public class StatementProcessorService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    private final GeminiService geminiService;
    private final IncomeService incomeService;
    private final ExpenseService expenseService;

    public StatementProcessorService(GeminiService geminiService, IncomeService incomeService, ExpenseService expenseService) {
        this.geminiService = geminiService;
        this.incomeService = incomeService;
        this.expenseService = expenseService;
    }

    public void processStatement(MultipartFile file, String userEmail) throws Exception {
        String pdfText;
        try (PDDocument document = PDDocument.load(file.getInputStream())) {
            pdfText = new PDFTextStripper().getText(document);
        }
        String p=cleanPdfText(pdfText);
        String prompt = """
            Analyze the following bank transactions. 
            Return ONLY a valid JSON object with a "transactions" key containing an array of objects.
                IMPORTANT CLASSIFICATION RULES:
                
                1. If description contains:
                   - "ADD-MONEY", "WALLET LOAD", "SELF TRANSFER" ,"Friend"
                   → classify as "Personal Transfer"
                
                2. If description contains:
                   - "UPI to", "PAYTM TO", person's name, merchant name
                   → classify as normal expense category (Food, Shopping, etc.)
                
                3. If description contains:
                   - "SIP", "MF", "MUTUAL FUND", "INVESTMENT"
                   → classify as "Investment"
                
                4. If unclear transfer with no merchant context
                   → classify as "Transfer Expense"

            Format:
            {
              "transactions": [
                {
                  "type": "INCOME or EXPENSE",
                  "amount": 100.00,
                  "description": "string",
                  "date": "YYYY-MM-DD",
                  "category": "Food | Rent | Utility | Salary | Shopping | Health | Investment | ATM Cash Withdrawal | Bank Charges | GST | Recharge | Subscription | Personal Transfer | Transfer Expense | Travel | Entertainment | Insurance | Loan | Tax | Others"
                }
              ]
            }
            
            Transactions Text:
            """ + p;

        JsonNode outputNode = geminiService.generateJsonResponse(prompt);
        JsonNode txArray = outputNode.get("transactions");

        if (txArray == null || !txArray.isArray()) {
            throw new RuntimeException("Invalid AI response format: 'transactions' array missing");
        }

        for (JsonNode tx : txArray) {
            String type = tx.get("type").asText();
            Map<String, Object> txMap = objectMapper.convertValue(tx, new TypeReference<>() {});

            if ("INCOME".equalsIgnoreCase(type)) {
                saveAsIncome(txMap, userEmail);
            } else {
                saveAsExpense(txMap, userEmail);
            }
        }
    }

    private void saveAsIncome(Map<String, Object> data, String email) {
        IncomeRequest dto = new IncomeRequest();
        dto.setAmount(Double.parseDouble(data.get("amount").toString()));
        dto.setSource((String) data.get("description"));
        dto.setDate(LocalDate.parse((String) data.get("date")));
        incomeService.addIncome(email, dto);
    }

    private void saveAsExpense(Map<String, Object> data, String email) {
        ExpenseRequest dto = new ExpenseRequest();
        dto.setAmount(Double.parseDouble(data.get("amount").toString()));
        dto.setDescription((String) data.get("description"));
        dto.setCategory((String) data.get("category"));
        dto.setDate(LocalDate.parse((String) data.get("date")));
        expenseService.addExpense(email, dto);
    }

    private String cleanPdfText(String rawText) {
        if (rawText == null || rawText.isEmpty()) return "";

        String[] lines = rawText.split("\\r?\\n");
        StringBuilder cleaned = new StringBuilder();

        for (String line : lines) {
            String trimmed = line.trim();

            if (trimmed.isEmpty() || trimmed.length() < 3) continue;

            String lower = trimmed.toLowerCase();
            if (lower.contains("page") ||
                    lower.contains("confidential") ||
                    lower.contains("all rights reserved") ||
                    lower.contains("generated on") ||
                    lower.contains("terms and conditions")) {
                continue;
            }

            if (!trimmed.matches(".*\\d.*")) {
                continue;
            }

            cleaned.append(trimmed).append("\n");
        }

        return cleaned.toString();
    }
}