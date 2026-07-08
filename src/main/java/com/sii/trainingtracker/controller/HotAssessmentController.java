package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.model.HotAssessment;
import com.sii.trainingtracker.service.HotAssessmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assessments/hot")
public class HotAssessmentController {

    private final HotAssessmentService hotAssessmentService;

    public HotAssessmentController(HotAssessmentService hotAssessmentService) {
        this.hotAssessmentService = hotAssessmentService;
    }

    @GetMapping
    public List<HotAssessment> getAll() {
        return hotAssessmentService.getAll();
    }

    @GetMapping("/by-enrollment/{enrollmentId}")
    public ResponseEntity<HotAssessment> getByEnrollment(@PathVariable String enrollmentId) {
        return hotAssessmentService.getByEnrollmentId(enrollmentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public HotAssessment submit(@Valid @RequestBody HotAssessment assessment) {
        return hotAssessmentService.submit(assessment);
    }
}