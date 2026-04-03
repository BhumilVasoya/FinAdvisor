package com.example.FinAdvisor.controller;

import com.example.FinAdvisor.service.StatementProcessorService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/statements")
public class StatementController {

    private final StatementProcessorService processorService;

    public StatementController(StatementProcessorService processorService) {
        this.processorService = processorService;
    }

    @PostMapping(value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadStatement(
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        try {
            processorService.processStatement(file, authentication.getName());
            return ResponseEntity.ok("Statement processed successfully.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
        }
    }
}
