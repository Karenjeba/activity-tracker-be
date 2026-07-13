package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.client.ChatAnswer;
import com.sii.trainingtracker.client.PythonAiServiceClient;
import com.sii.trainingtracker.exception.ResourceNotFoundException;
import com.sii.trainingtracker.model.ChatMessage;
import com.sii.trainingtracker.model.ChatSession;
import com.sii.trainingtracker.repository.ChatMessageRepository;
import com.sii.trainingtracker.repository.ChatSessionRepository;
import com.sii.trainingtracker.service.ChatService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ChatServiceImpl implements ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatServiceImpl.class);

    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final PythonAiServiceClient pythonAiServiceClient;
    private final int chatTopK;

    public ChatServiceImpl(ChatSessionRepository chatSessionRepository,
                            ChatMessageRepository chatMessageRepository,
                            PythonAiServiceClient pythonAiServiceClient,
                            @Value("${python-ai-service.chat-top-k}") int chatTopK) {
        this.chatSessionRepository = chatSessionRepository;
        this.chatMessageRepository = chatMessageRepository;
        this.pythonAiServiceClient = pythonAiServiceClient;
        this.chatTopK = chatTopK;
    }

    @Override
    public ChatSession startSession(String userId, String lessonContextId) {
        log.info("Starting chat session: userId={}, lessonContextId={}", userId, lessonContextId);
        ChatSession session = new ChatSession(null, userId, Instant.now(), lessonContextId);
        return chatSessionRepository.save(session);
    }

    @Override
    public ChatMessage postMessage(String sessionId, String text) {
        ChatSession session = chatSessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("ChatSession", sessionId));

        chatMessageRepository.save(new ChatMessage(null, sessionId, ChatMessage.Role.USER, text, List.of(), Instant.now()));

        ChatAnswer answer = pythonAiServiceClient.chat(text, session.lessonContextId(), chatTopK);

        List<ChatMessage.Citation> citations = answer.citations().stream()
                .map(c -> new ChatMessage.Citation(c.sourceFileName(), c.heading()))
                .toList();

        ChatMessage assistantMessage = new ChatMessage(
                null, sessionId, ChatMessage.Role.ASSISTANT, answer.answer(), citations, Instant.now());
        return chatMessageRepository.save(assistantMessage);
    }

    @Override
    public List<ChatMessage> getMessages(String sessionId) {
        return chatMessageRepository.findBySessionIdOrderByCreatedAt(sessionId);
    }
}
