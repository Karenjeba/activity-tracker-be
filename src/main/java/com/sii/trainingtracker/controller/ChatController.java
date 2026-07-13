package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.dto.ChatMessageRequestDto;
import com.sii.trainingtracker.dto.StartChatSessionRequestDto;
import com.sii.trainingtracker.model.ChatMessage;
import com.sii.trainingtracker.model.ChatSession;
import com.sii.trainingtracker.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/sessions")
    public ChatSession startSession(@RequestParam String userId,
                                     @RequestBody(required = false) StartChatSessionRequestDto request) {
        String lessonContextId = request != null ? request.lessonId() : null;
        return chatService.startSession(userId, lessonContextId);
    }

    @PostMapping("/sessions/{sessionId}/messages")
    public ChatMessage postMessage(@PathVariable String sessionId,
                                    @Valid @RequestBody ChatMessageRequestDto request) {
        return chatService.postMessage(sessionId, request.text());
    }

    @GetMapping("/sessions/{sessionId}/messages")
    public List<ChatMessage> getMessages(@PathVariable String sessionId) {
        return chatService.getMessages(sessionId);
    }
}
