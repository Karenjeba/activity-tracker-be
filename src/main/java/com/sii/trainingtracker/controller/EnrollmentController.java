package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.model.Enrollment;
import com.sii.trainingtracker.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @GetMapping
    public List<Enrollment> getAll(@RequestParam(required = false) String employeeId,
                                   @RequestParam(required = false) String trainingId) {
        return enrollmentService.getAll(employeeId, trainingId);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Enrollment> getById(@PathVariable String id) {
        return enrollmentService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Enrollment create(@Valid @RequestBody Enrollment enrollment) {
        return enrollmentService.create(enrollment);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Enrollment> updateStatus(@PathVariable String id,
                                                   @RequestParam Enrollment.Status status) {
        return enrollmentService.updateStatus(id, status)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}