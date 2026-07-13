package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.client.GradedAnswer;
import com.sii.trainingtracker.client.PythonAiServiceClient;
import com.sii.trainingtracker.dto.QuizAnswerDto;
import com.sii.trainingtracker.dto.QuizResultDto;
import com.sii.trainingtracker.dto.QuizSubmissionDto;
import com.sii.trainingtracker.exception.BadRequestException;
import com.sii.trainingtracker.exception.ResourceNotFoundException;
import com.sii.trainingtracker.model.Module;
import com.sii.trainingtracker.model.UserProgress;
import com.sii.trainingtracker.repository.ModuleRepository;
import com.sii.trainingtracker.repository.UserProgressRepository;
import com.sii.trainingtracker.service.UserProgressService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuizServiceImplTest {

    @Mock
    private ModuleRepository moduleRepository;
    @Mock
    private UserProgressRepository userProgressRepository;
    @Mock
    private UserProgressService userProgressService;
    @Mock
    private PythonAiServiceClient pythonAiServiceClient;

    @InjectMocks
    private QuizServiceImpl quizService;

    private Module module;
    private UserProgress progress;

    @BeforeEach
    void setUp() {
        Module.QuizQuestion q1 = new Module.QuizQuestion(
                "Q1", Module.QuizQuestion.QuestionType.MCQ, List.of("A", "B"), 0, "", "because A");
        Module.QuizQuestion q2 = new Module.QuizQuestion(
                "Q2", Module.QuizQuestion.QuestionType.MCQ, List.of("A", "B"), 1, "", "because B");

        module = new Module("module-1", "course-1", "Module One", 0,
                new Module.UnlockRule(Module.UnlockRule.Type.PASS_PREVIOUS_MODULE, 0.8),
                List.of("lesson-1"), List.of(q1, q2), true);

        UserProgress.ModuleProgress mp1 = new UserProgress.ModuleProgress(
                "module-1", UserProgress.ModuleProgress.Status.IN_PROGRESS, 0.0, 0);
        UserProgress.ModuleProgress mp2 = new UserProgress.ModuleProgress(
                "module-2", UserProgress.ModuleProgress.Status.LOCKED, 0.0, 0);
        progress = new UserProgress("progress-1", "user-1", "course-1", List.of(mp1, mp2), null);
    }

    @Test
    void submitQuiz_allCorrect_passesAndUnlocksNextModule() {
        when(moduleRepository.findById("module-1")).thenReturn(Optional.of(module));
        when(userProgressService.getOrCreate("user-1", "course-1")).thenReturn(progress);
        when(userProgressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        QuizSubmissionDto submission = new QuizSubmissionDto(
                List.of(new QuizAnswerDto(0, null), new QuizAnswerDto(1, null)));
        QuizResultDto result = quizService.submitQuiz("module-1", "user-1", submission);

        assertThat(result.score()).isEqualTo(1.0);
        assertThat(result.passed()).isTrue();
        assertThat(result.nextModuleUnlocked()).isTrue();
        assertThat(result.questionResults()).hasSize(2);
        assertThat(result.questionResults().get(0).correct()).isTrue();
        assertThat(result.questionResults().get(1).correct()).isTrue();
    }

    @Test
    void submitQuiz_belowThreshold_failsAndDoesNotUnlock() {
        when(moduleRepository.findById("module-1")).thenReturn(Optional.of(module));
        when(userProgressService.getOrCreate("user-1", "course-1")).thenReturn(progress);
        when(userProgressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        QuizSubmissionDto submission = new QuizSubmissionDto(
                List.of(new QuizAnswerDto(0, null), new QuizAnswerDto(0, null))); // second answer wrong
        QuizResultDto result = quizService.submitQuiz("module-1", "user-1", submission);

        assertThat(result.score()).isEqualTo(0.5);
        assertThat(result.passed()).isFalse();
        assertThat(result.nextModuleUnlocked()).isFalse();
    }

    @Test
    void submitQuiz_wrongAnswerCount_throwsBadRequest() {
        when(moduleRepository.findById("module-1")).thenReturn(Optional.of(module));

        QuizSubmissionDto submission = new QuizSubmissionDto(List.of(new QuizAnswerDto(0, null)));

        assertThatThrownBy(() -> quizService.submitQuiz("module-1", "user-1", submission))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void submitQuiz_moduleNotFound_throwsResourceNotFound() {
        when(moduleRepository.findById("missing")).thenReturn(Optional.empty());

        QuizSubmissionDto submission = new QuizSubmissionDto(
                List.of(new QuizAnswerDto(0, null), new QuizAnswerDto(1, null)));

        assertThatThrownBy(() -> quizService.submitQuiz("missing", "user-1", submission))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void submitQuiz_alreadyLastModule_doesNotUnlockAnything() {
        UserProgress.ModuleProgress onlyModule = new UserProgress.ModuleProgress(
                "module-1", UserProgress.ModuleProgress.Status.IN_PROGRESS, 0.0, 0);
        UserProgress singleModuleProgress = new UserProgress(
                "progress-1", "user-1", "course-1", List.of(onlyModule), null);

        when(moduleRepository.findById("module-1")).thenReturn(Optional.of(module));
        when(userProgressService.getOrCreate("user-1", "course-1")).thenReturn(singleModuleProgress);
        when(userProgressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        QuizSubmissionDto submission = new QuizSubmissionDto(
                List.of(new QuizAnswerDto(0, null), new QuizAnswerDto(1, null)));
        QuizResultDto result = quizService.submitQuiz("module-1", "user-1", submission);

        assertThat(result.passed()).isTrue();
        assertThat(result.nextModuleUnlocked()).isFalse();
    }

    @Test
    void submitQuiz_shortAnswerQuestion_gradedByAiService() {
        Module.QuizQuestion shortAnswerQuestion = new Module.QuizQuestion(
                "Why rotate credentials?", Module.QuizQuestion.QuestionType.SHORT_ANSWER,
                List.of(), -1, "Limits exposure window", "Rotation reduces risk.");
        Module moduleWithShortAnswer = new Module("module-1", "course-1", "Module One", 0,
                new Module.UnlockRule(Module.UnlockRule.Type.PASS_PREVIOUS_MODULE, 0.8),
                List.of("lesson-1"), List.of(shortAnswerQuestion), true);

        when(moduleRepository.findById("module-1")).thenReturn(Optional.of(moduleWithShortAnswer));
        when(userProgressService.getOrCreate("user-1", "course-1")).thenReturn(progress);
        when(userProgressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(pythonAiServiceClient.gradeAnswer(anyString(), anyString(), anyString()))
                .thenReturn(new GradedAnswer(true, "Correctly explains the rotation policy."));

        QuizSubmissionDto submission = new QuizSubmissionDto(
                List.of(new QuizAnswerDto(null, "Because leaked credentials expire quickly")));
        QuizResultDto result = quizService.submitQuiz("module-1", "user-1", submission);

        assertThat(result.score()).isEqualTo(1.0);
        assertThat(result.questionResults().get(0).correct()).isTrue();
        assertThat(result.questionResults().get(0).feedback()).isEqualTo("Correctly explains the rotation policy.");
    }

    @Test
    void submitQuiz_shortAnswerBlank_scoredIncorrectWithoutCallingAiService() {
        Module.QuizQuestion shortAnswerQuestion = new Module.QuizQuestion(
                "Why rotate credentials?", Module.QuizQuestion.QuestionType.SHORT_ANSWER,
                List.of(), -1, "Limits exposure window", "Rotation reduces risk.");
        Module moduleWithShortAnswer = new Module("module-1", "course-1", "Module One", 0,
                new Module.UnlockRule(Module.UnlockRule.Type.PASS_PREVIOUS_MODULE, 0.8),
                List.of("lesson-1"), List.of(shortAnswerQuestion), true);

        when(moduleRepository.findById("module-1")).thenReturn(Optional.of(moduleWithShortAnswer));
        when(userProgressService.getOrCreate("user-1", "course-1")).thenReturn(progress);
        when(userProgressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        QuizSubmissionDto submission = new QuizSubmissionDto(List.of(new QuizAnswerDto(null, "  ")));
        QuizResultDto result = quizService.submitQuiz("module-1", "user-1", submission);

        assertThat(result.questionResults().get(0).correct()).isFalse();
    }
}
