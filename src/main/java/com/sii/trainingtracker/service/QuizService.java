package com.sii.trainingtracker.service;

import com.sii.trainingtracker.dto.QuizResultDto;
import com.sii.trainingtracker.dto.QuizSubmissionDto;

public interface QuizService {

    QuizResultDto submitQuiz(String moduleId, String userId, QuizSubmissionDto submission);
}
