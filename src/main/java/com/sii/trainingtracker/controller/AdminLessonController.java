package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.service.ModuleReviewService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/lessons")
public class AdminLessonController {

    private final ModuleReviewService moduleReviewService;

    public AdminLessonController(ModuleReviewService moduleReviewService) {
        this.moduleReviewService = moduleReviewService;
    }

    public record UpdateLessonRequest(String title, String summary, String difficulty, List<String> bulletPoints) {
    }

    @PutMapping("/{lessonId}")
    public ResponseEntity<Void> update(@PathVariable String lessonId, @RequestBody UpdateLessonRequest request) {
        moduleReviewService.updateLesson(lessonId, request.title(), request.summary(), request.difficulty(),
                request.bulletPoints());
        return ResponseEntity.noContent().build();
    }

    public record RegenerateLessonRequest(String instruction) {
    }

    @PostMapping("/{lessonId}/regenerate")
    public ResponseEntity<Void> regenerate(@PathVariable String lessonId,
                                            @RequestBody(required = false) RegenerateLessonRequest request) {
        moduleReviewService.regenerateLesson(lessonId, request != null ? request.instruction() : null);
        return ResponseEntity.noContent().build();
    }
}
