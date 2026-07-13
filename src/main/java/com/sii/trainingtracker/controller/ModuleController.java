package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.dto.LessonSummaryDto;
import com.sii.trainingtracker.dto.ModuleQuizDto;
import com.sii.trainingtracker.dto.QuizResultDto;
import com.sii.trainingtracker.dto.QuizSubmissionDto;
import com.sii.trainingtracker.service.ModuleService;
import com.sii.trainingtracker.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/modules")
public class ModuleController {

    private final ModuleService moduleService;
    private final QuizService quizService;

    public ModuleController(ModuleService moduleService, QuizService quizService) {
        this.moduleService = moduleService;
        this.quizService = quizService;
    }

    @GetMapping("/{moduleId}/lessons")
    public List<LessonSummaryDto> getLessons(@PathVariable String moduleId, @RequestParam String userId) {
        return moduleService.getLessonsForModule(moduleId, userId).stream()
                .map(lesson -> new LessonSummaryDto(lesson.id(), lesson.moduleId(), lesson.title(), lesson.difficulty()))
                .toList();
    }

    @GetMapping("/{moduleId}/quiz")
    public ModuleQuizDto getQuiz(@PathVariable String moduleId, @RequestParam String userId) {
        return moduleService.getModuleQuiz(moduleId, userId);
    }

    @PostMapping("/{moduleId}/quiz/submit")
    public QuizResultDto submitQuiz(@PathVariable String moduleId,
                                     @RequestParam String userId,
                                     @Valid @RequestBody QuizSubmissionDto submission) {
        return quizService.submitQuiz(moduleId, userId, submission);
    }
}
