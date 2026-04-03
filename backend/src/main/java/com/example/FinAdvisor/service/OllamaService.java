package com.example.FinAdvisor.service;

import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class OllamaService {

//    private static final String OLLAMA_URL = "http://localhost:11434/api/generate";
//    private static final String MODEL = "llama3.2:3b";
//
//    private final RestTemplate restTemplate = new RestTemplate();
//
//    // 🔹 PUBLIC METHOD: Decide Income or Expense
//    public String predictTransactionType(String description) {
//
//
//
//        String prompt = """
//            Decide whether this bank transaction is Income or Expense.
//
//            Transaction:
//            "%s"
//
//            Rules:
//            - Respond ONLY with: Income or Expense
//            - No explanation
//            """.formatted(description);
//        System.out.println("Calling Ollama with prompt: " + prompt);
//
//        return callOllama(prompt);
//
//    }
//
//    // 🔹 PUBLIC METHOD: Predict Expense Category
//    public String predictCategory(String description) {
//
//        String prompt = """
//Choose EXACTLY ONE category:
//Food, Travel, Shopping, Bills, Rent, Salary, Investment, Healthcare, Other
//
//Transaction:
//"%s"
//
//Rules:
//- Respond ONLY with the category name
//""".formatted(description);
//
//        return callOllama(prompt);
//    }
//
//    // 🔥 MISSING METHOD (THIS FIXES YOUR ERROR)
//    private String callOllama(String prompt) {
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//
//        Map<String, Object> body = new HashMap<>();
//        body.put("model", MODEL);
//        body.put("prompt", prompt);
//        body.put("stream", false);
//
//        HttpEntity<Map<String, Object>> request =
//                new HttpEntity<>(body, headers);
//
//        ResponseEntity<Map> response =
//                restTemplate.postForEntity(OLLAMA_URL, request, Map.class);
//
//        if (response.getBody() == null) {
//            return "Other";
//        }
//
//        Object result = response.getBody().get("response");
//        return result == null ? "Other" : result.toString().trim();
//    }
}
