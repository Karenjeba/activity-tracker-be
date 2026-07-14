package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.dto.ModuleReviewDto;
import com.sii.trainingtracker.model.Module;
import com.sii.trainingtracker.service.ModuleReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/modules")
public class AdminModuleReviewController {

    private final ModuleReviewService moduleReviewService;

    public AdminModuleReviewController(ModuleReviewService moduleReviewService) {
        this.moduleReviewService = moduleReviewService;
    }

    @GetMapping("/pending-review")
    public List<Module> getPendingReview() {
        return moduleReviewService.getPendingReview();
    }

    @GetMapping("/{moduleId}/review")
    public ModuleReviewDto getReview(@PathVariable String moduleId) {
        return moduleReviewService.getReviewContent(moduleId);
    }

    @PostMapping("/{moduleId}/publish")
    public ResponseEntity<Void> publish(@PathVariable String moduleId) {
        moduleReviewService.publish(moduleId);
        return ResponseEntity.noContent().build();
    }

    public record RenameModuleRequest(String title) {
    }

    @PutMapping("/{moduleId}")
    public ResponseEntity<Void> rename(@PathVariable String moduleId, @RequestBody RenameModuleRequest request) {
        moduleReviewService.renameModule(moduleId, request.title());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{moduleId}/quiz")
    public ResponseEntity<Void> updateQuiz(@PathVariable String moduleId,
                                            @RequestBody List<Module.QuizQuestion> quiz) {
        moduleReviewService.updateQuiz(moduleId, quiz);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{moduleId}/lesson-order")
    public ResponseEntity<Void> reorderLessons(@PathVariable String moduleId, @RequestBody List<String> lessonIds) {
        moduleReviewService.reorderLessons(moduleId, lessonIds);
        return ResponseEntity.noContent().build();
    }

    public record RegenerateRequest(String instruction) {
    }

    @PostMapping("/{moduleId}/quiz/{questionIndex}/regenerate")
    public ResponseEntity<Void> regenerateQuizQuestion(@PathVariable String moduleId,
                                                        @PathVariable int questionIndex,
                                                        @RequestBody(required = false) RegenerateRequest request) {
        moduleReviewService.regenerateQuizQuestion(moduleId, questionIndex, request != null ? request.instruction() : null);
        return ResponseEntity.noContent().build();
    }
}
