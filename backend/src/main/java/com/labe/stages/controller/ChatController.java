package com.labe.stages.controller;

import com.labe.stages.dto.ChatRequest;
import com.labe.stages.dto.ChatResponse;
import com.labe.stages.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        String botReply = chatService.sendMessage(request.getMessage());
        return ResponseEntity.ok(new ChatResponse(botReply));
    }
}
