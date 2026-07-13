package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.ChatSession;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatSessionRepository extends MongoRepository<ChatSession, String> {
}
