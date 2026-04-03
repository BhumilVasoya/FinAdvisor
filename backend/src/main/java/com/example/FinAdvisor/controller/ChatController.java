package com.example.FinAdvisor.controller;

import com.example.FinAdvisor.dto.ai.ChatRequest;
import com.example.FinAdvisor.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<String> chat(
            @RequestBody ChatRequest request,
            Authentication authentication
    ) {
        String response =
                chatService.processMessage(
                        request.getMessage(),
                        authentication.getName()
                );
        return ResponseEntity.ok(response);
    }

}