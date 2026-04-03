package com.example.FinAdvisor.service;

import com.example.FinAdvisor.entity.ChatSession;
import com.example.FinAdvisor.repository.ChatSessionRepository;
import org.springframework.stereotype.Service;

@Service
public class ConversationMemoryService {

    private final ChatSessionRepository repository;

    public ConversationMemoryService(ChatSessionRepository repository) {
        this.repository = repository;
    }

    public ChatSession getSession(String email) {
        return repository.findByUserEmail(email)
                .orElseGet(() -> {
                    ChatSession session = new ChatSession();
                    session.setUserEmail(email);
                    session.setConversationHistory("");
                    return repository.save(session);
                });
    }

    public void appendMessage(ChatSession session,
                              String role,
                              String message) {

        String history = session.getConversationHistory();
        history += role + ": " + message + "\n";
        session.setConversationHistory(history);

        repository.save(session);
    }
}

