package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.client.GradedAnswer;
import com.sii.trainingtracker.client.PythonAiServiceClient;
import com.sii.trainingtracker.dto.QuestionResultDto;
import com.sii.trainingtracker.dto.QuizAnswerDto;
import com.sii.trainingtracker.dto.QuizResultDto;
import com.sii.trainingtracker.dto.QuizSubmissionDto;
import com.sii.trainingtracker.exception.BadRequestException;
import com.sii.trainingtracker.exception.ResourceNotFoundException;
import com.sii.trainingtracker.model.Module;
import com.sii.trainingtracker.model.UserProgress;
import com.sii.trainingtracker.repository.ModuleRepository;
import com.sii.trainingtracker.repository.UserProgressRepository;
import com.sii.trainingtracker.service.QuizService;
import com.sii.trainingtracker.service.UserProgressService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class QuizServiceImpl implements QuizService {

    private static final Logger log = LoggerFactory.getLogger(QuizServiceImpl.class);

    private final ModuleRepository moduleRepository;
    private final UserProgressRepository userProgressRepository;
    private final UserProgressService userProgressService;
    private final PythonAiServiceClient pythonAiServiceClient;

    public QuizServiceImpl(ModuleRepository moduleRepository,
                            UserProgressRepository userProgressRepository,
                            UserProgressService userProgressService,
                            PythonAiServiceClient pythonAiServiceClient) {
        this.moduleRepository = moduleRepository;
        this.userProgressRepository = userProgressRepository;
        this.userProgressService = userProgressService;
        this.pythonAiServiceClient = pythonAiServiceClient;
    }

    @Override
    public QuizResultDto submitQuiz(String moduleId, String userId, QuizSubmissionDto submission) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));

        List<Module.QuizQuestion> questions = module.quiz();
        if (submission.answers().size() != questions.size()) {
            throw new BadRequestException(
                    "Expected " + questions.size() + " answers, got " + submission.answers().size());
        }

        List<QuestionResultDto> questionResults = new ArrayList<>();
        int correctCount = 0;
        for (int i = 0; i < questions.size(); i++) {
            Module.QuizQuestion question = questions.get(i);
            QuizAnswerDto answer = submission.answers().get(i);
            QuestionResultDto result = gradeQuestion(question, answer);
            if (result.correct()) {
                correctCount++;
            }
            questionResults.add(result);
        }

        double score = questions.isEmpty() ? 0.0 : (double) correctCount / questions.size();
        double minScore = module.unlockRule() != null ? module.unlockRule().minScore() : 0.8;
        boolean passed = score >= minScore;

        UserProgress progress = userProgressService.getOrCreate(userId, module.courseId());
        boolean nextModuleUnlocked = updateProgress(progress, module, score, passed);

        log.info("Quiz submitted: moduleId={}, userId={}, score={}, passed={}", moduleId, userId, score, passed);
        return new QuizResultDto(score, passed, nextModuleUnlocked, questionResults);
    }

    private QuestionResultDto gradeQuestion(Module.QuizQuestion question, QuizAnswerDto answer) {
        if (question.type() == Module.QuizQuestion.QuestionType.SHORT_ANSWER) {
            String learnerAnswer = answer != null && answer.text() != null ? answer.text() : "";
            if (learnerAnswer.isBlank()) {
                return new QuestionResultDto(false, -1, question.explanation(), "No answer provided.");
            }
            GradedAnswer graded = pythonAiServiceClient.gradeAnswer(
                    question.question(), question.modelAnswer(), learnerAnswer);
            return new QuestionResultDto(graded.correct(), -1, question.explanation(), graded.feedback());
        }

        boolean correct = answer != null && answer.selectedIndex() != null
                && answer.selectedIndex() == question.correctIndex();
        return new QuestionResultDto(correct, question.correctIndex(), question.explanation(), null);
    }

    private boolean updateProgress(UserProgress progress, Module module, double score, boolean passed) {
        List<UserProgress.ModuleProgress> updated = new ArrayList<>();
        boolean nextModuleUnlocked = false;
        boolean foundCurrent = false;

        List<UserProgress.ModuleProgress> existing = progress.moduleProgress();
        for (int i = 0; i < existing.size(); i++) {
            UserProgress.ModuleProgress mp = existing.get(i);
            if (mp.moduleId().equals(module.id())) {
                foundCurrent = true;
                double bestScore = Math.max(mp.bestScore(), score);
                UserProgress.ModuleProgress.Status status = passed
                        ? UserProgress.ModuleProgress.Status.PASSED
                        : UserProgress.ModuleProgress.Status.IN_PROGRESS;
                updated.add(new UserProgress.ModuleProgress(mp.moduleId(), status, bestScore, mp.attempts() + 1));

                if (passed && i + 1 < existing.size()) {
                    UserProgress.ModuleProgress next = existing.get(i + 1);
                    if (next.status() == UserProgress.ModuleProgress.Status.LOCKED) {
                        updated.add(new UserProgress.ModuleProgress(
                                next.moduleId(), UserProgress.ModuleProgress.Status.IN_PROGRESS,
                                next.bestScore(), next.attempts()));
                        nextModuleUnlocked = true;
                        i++;
                    }
                }
            } else {
                updated.add(mp);
            }
        }

        if (!foundCurrent) {
            throw new ResourceNotFoundException("ModuleProgress", module.id());
        }

        UserProgress saved = new UserProgress(progress.id(), progress.userId(), progress.courseId(),
                updated, Instant.now());
        userProgressRepository.save(saved);
        return nextModuleUnlocked;
    }
}
