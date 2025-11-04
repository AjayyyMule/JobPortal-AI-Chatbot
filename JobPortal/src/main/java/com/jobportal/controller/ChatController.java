package com.jobportal.controller;

import com.jobportal.model.ChatHistory;
import com.jobportal.model.User;
import com.jobportal.repository.UserRepository;
import com.jobportal.service.ChatService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @Autowired
    private UserRepository userRepository;

    private Optional<User> getCurrentUser(Authentication auth) {
        return userRepository.findByEmail(auth.getName());
    }

    @PostMapping
    public ResponseEntity<?> sendPrompt(@RequestBody Map<String, String> body, Authentication auth) {
        Optional<User> userOpt = getCurrentUser(auth);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        String prompt = body.get("prompt");
        if (prompt == null || prompt.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Prompt cannot be empty"));
        }

        ChatHistory chat = chatService.processChat(userOpt.get(), prompt);
        return ResponseEntity.ok(chat);
    }

    @GetMapping("/history")
    public ResponseEntity<?> getHistory(Authentication auth) {
        Optional<User> userOpt = getCurrentUser(auth);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        List<ChatHistory> chats = chatService.getChatHistory(userOpt.get().getId());
        return ResponseEntity.ok(chats);
    }
}











