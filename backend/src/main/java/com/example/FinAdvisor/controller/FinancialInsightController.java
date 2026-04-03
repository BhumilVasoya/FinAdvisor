package com.example.FinAdvisor.controller;

import com.example.FinAdvisor.dto.ai.AIFinancialInsightDTO;
import com.example.FinAdvisor.service.FinancialInsightService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai-insights")
public class FinancialInsightController {

    private final FinancialInsightService insightService;
    public FinancialInsightController(FinancialInsightService insightService) {
        this.insightService = insightService;
    }

    @GetMapping("/monthly")
    public AIFinancialInsightDTO getAIInsights(
            Authentication authentication) throws Exception {
        return insightService.generateAIInsights(authentication.getName());
    }

}
