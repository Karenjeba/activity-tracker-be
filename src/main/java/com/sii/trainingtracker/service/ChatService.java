package com.sii.trainingtracker.service;

import com.sii.trainingtracker.model.ChatMessage;
import com.sii.trainingtracker.model.ChatSession;

import java.util.List;

public interface ChatService {

    ChatSession startSession(String userId, String lessonContextId);

    ChatMessage postMessage(String sessionId, String text);

    List<ChatMessage> getMessages(String sessionId);
}
