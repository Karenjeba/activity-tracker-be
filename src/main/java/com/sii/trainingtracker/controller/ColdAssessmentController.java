package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.model.ColdAssessment;
import com.sii.trainingtracker.service.ColdAssessmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assessments/cold")
public class ColdAssessmentController {

    private final ColdAssessmentService coldAssessmentService;

    public ColdAssessmentController(ColdAssessmentService coldAssessmentService) {
        this.coldAssessmentService = coldAssessmentService;
    }

    @GetMapping
    public List<ColdAssessment> getAll() {
        return coldAssessmentService.getAll();
    }

    @GetMapping("/by-enrollment/{enrollmentId}")
    public ResponseEntity<ColdAssessment> getByEnrollment(@PathVariable String enrollmentId) {
        return coldAssessmentService.getByEnrollmentId(enrollmentId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ColdAssessment submit(@Valid @RequestBody ColdAssessment assessment) {
        return coldAssessmentService.submit(assessment);
    }
}