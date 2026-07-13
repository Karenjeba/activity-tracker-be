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
}
