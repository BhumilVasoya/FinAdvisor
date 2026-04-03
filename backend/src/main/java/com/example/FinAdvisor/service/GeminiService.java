package com.example.FinAdvisor.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

//    @Value("${gemini.api.key}")
    private String apiKey="Put your api key";
    private final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key="+apiKey;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JsonNode generateJsonResponse(String prompt) throws Exception {
        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(Map.of("text", prompt)))
                ),
                "generationConfig", Map.of(
                        "temperature", 0.0,
                        "response_mime_type", "application/json"
                )
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        String rawResponse = restTemplate.postForObject(GEMINI_URL, entity, String.class);

        JsonNode root = objectMapper.readTree(rawResponse);
        String modelGeneratedJson = root.path("candidates")
                .path(0).path("content").path("parts").path(0).path("text").asText().trim();

        if (modelGeneratedJson.startsWith("```")) {
            modelGeneratedJson = modelGeneratedJson.replaceAll("^```json|```$", "").trim();
        }

        return objectMapper.readTree(modelGeneratedJson);
    }

    public String ask(String prompt) {

        try {

            Map<String, Object> requestBody = Map.of(
                    "contents", List.of(
                            Map.of("parts",
                                    List.of(Map.of("text", prompt)))
                    )
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> entity =
                    new HttpEntity<>(requestBody, headers);

            String rawResponse =
                    restTemplate.postForObject(GEMINI_URL, entity, String.class);

            JsonNode root = objectMapper.readTree(rawResponse);

            return root.path("candidates")
                    .path(0)
                    .path("content")
                    .path("parts")
                    .path(0)
                    .path("text")
                    .asText();

        } catch (Exception e) {
            return "AI service temporarily unavailable."+e.getMessage();
        }
    }

    public String generalFinanceAnswer(String question) {
        return ask("""
        You are a professional financial advisor.
        Answer clearly and practically.
        
        Question:
        """ + question);
    }
}
