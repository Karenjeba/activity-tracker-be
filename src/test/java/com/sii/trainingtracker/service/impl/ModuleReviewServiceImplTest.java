package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.dto.ModuleReviewDto;
import com.sii.trainingtracker.exception.ResourceNotFoundException;
import com.sii.trainingtracker.model.Lesson;
import com.sii.trainingtracker.model.Module;
import com.sii.trainingtracker.repository.LessonRepository;
import com.sii.trainingtracker.repository.ModuleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModuleReviewServiceImplTest {

    @Mock
    private ModuleRepository moduleRepository;
    @Mock
    private LessonRepository lessonRepository;

    @InjectMocks
    private ModuleReviewServiceImpl moduleReviewService;

    @Test
    void getPendingReview_returnsUnpublishedModules() {
        Module unpublished = new Module("module-1", "course-1", "Module One", 0, null, List.of(), List.of(), false);
        when(moduleRepository.findByPublishedFalse()).thenReturn(List.of(unpublished));

        List<Module> result = moduleReviewService.getPendingReview();

        assertThat(result).containsExactly(unpublished);
    }

    @Test
    void getReviewContent_returnsModuleAndItsLessons() {
        Module module = new Module("module-1", "course-1", "Module One", 0, null, List.of("lesson-1"), List.of(), false);
        Lesson lesson = new Lesson("lesson-1", "module-1", "Lesson One", List.of(), "summary", "beginner", List.of());

        when(moduleRepository.findById("module-1")).thenReturn(Optional.of(module));
        when(lessonRepository.findByModuleId("module-1")).thenReturn(List.of(lesson));

        ModuleReviewDto dto = moduleReviewService.getReviewContent("module-1");

        assertThat(dto.module()).isEqualTo(module);
        assertThat(dto.lessons()).containsExactly(lesson);
    }

    @Test
    void getReviewContent_moduleNotFound_throws() {
        when(moduleRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> moduleReviewService.getReviewContent("missing"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void publish_flipsPublishedFlagAndPreservesOtherFields() {
        Module.UnlockRule unlockRule = new Module.UnlockRule(Module.UnlockRule.Type.PASS_PREVIOUS_MODULE, 0.8);
        Module.QuizQuestion question = new Module.QuizQuestion(
                "Q1", Module.QuizQuestion.QuestionType.MCQ, List.of("A", "B"), 0, "", "because A");
        Module module = new Module(
                "module-1", "course-1", "Module One", 2, unlockRule, List.of("lesson-1"), List.of(question), false);
        when(moduleRepository.findById("module-1")).thenReturn(Optional.of(module));

        moduleReviewService.publish("module-1");

        ArgumentCaptor<Module> captor = ArgumentCaptor.forClass(Module.class);
        verify(moduleRepository).save(captor.capture());

        Module saved = captor.getValue();
        assertThat(saved.published()).isTrue();
        assertThat(saved.id()).isEqualTo("module-1");
        assertThat(saved.title()).isEqualTo("Module One");
        assertThat(saved.order()).isEqualTo(2);
        assertThat(saved.unlockRule()).isEqualTo(unlockRule);
        assertThat(saved.lessonIds()).containsExactly("lesson-1");
        assertThat(saved.quiz()).containsExactly(question);
    }

    @Test
    void publish_moduleNotFound_throws() {
        when(moduleRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> moduleReviewService.publish("missing"))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
