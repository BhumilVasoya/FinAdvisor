package com.example.FinAdvisor.service;

import com.example.FinAdvisor.dto.ai.IntentResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

@Service
public class IntentDetectionService {

    private final GeminiService geminiService;
    private final ObjectMapper objectMapper;

    public IntentDetectionService(GeminiService geminiService, ObjectMapper objectMapper) {
        this.geminiService = geminiService;
        this.objectMapper = objectMapper;
    }

    public IntentResult detectIntent(String message) {

        String prompt = """
        Analyze this financial question and return JSON:
        
        {
          "intent": "summary | investment | savings | general",
          "period": "this month | last month | this year"
        }
        
        Question:
        """ + message;

        try {
            JsonNode response =
                    geminiService.generateJsonResponse(prompt);

            String intent =
                    response.get("intent").asText();

            String period =
                    response.get("period").asText();

            return new IntentResult(intent, period);

        } catch (Exception e) {
            return new IntentResult("general", "none");
        }
    }
}

