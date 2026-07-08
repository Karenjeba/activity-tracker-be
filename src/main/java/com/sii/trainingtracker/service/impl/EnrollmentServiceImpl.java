package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.model.Enrollment;
import com.sii.trainingtracker.repository.EnrollmentRepository;
import com.sii.trainingtracker.service.EnrollmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    private static final Logger log = LoggerFactory.getLogger(EnrollmentServiceImpl.class);

    private final EnrollmentRepository enrollmentRepository;

    public EnrollmentServiceImpl(EnrollmentRepository enrollmentRepository) {
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    public List<Enrollment> getAll(String employeeId, String trainingId) {
        log.debug("Fetching enrollments: employeeId={}, trainingId={}", employeeId, trainingId);
        if (employeeId != null) return enrollmentRepository.findByEmployeeId(employeeId);
        if (trainingId != null) return enrollmentRepository.findByTrainingId(trainingId);
        return enrollmentRepository.findAll();
    }

    @Override
    public Optional<Enrollment> getById(String id) {
        log.debug("Fetching enrollment: id={}", id);
        return enrollmentRepository.findById(id);
    }

    @Override
    public Enrollment create(Enrollment enrollment) {
        log.info("Creating enrollment: employeeId={}, trainingId={}",
                enrollment.employeeId(), enrollment.trainingId());
        Enrollment toSave = new Enrollment(
                enrollment.id(),
                enrollment.employeeId(),
                enrollment.trainingId(),
                enrollment.status() == null ? Enrollment.Status.ENROLLED : enrollment.status(),
                enrollment.enrolledAt() == null ? LocalDate.now() : enrollment.enrolledAt(),
                enrollment.completedAt()
        );
        Enrollment saved = enrollmentRepository.save(toSave);
        log.info("Enrollment created: id={}", saved.id());
        return saved;
    }

    @Override
    public Optional<Enrollment> updateStatus(String id, Enrollment.Status status) {
        log.info("Updating enrollment status: id={}, newStatus={}", id, status);
        Optional<Enrollment> result = enrollmentRepository.findById(id).map(existing -> {
            LocalDate completedAt = status == Enrollment.Status.COMPLETED
                    ? LocalDate.now() : existing.completedAt();
            Enrollment updated = new Enrollment(existing.id(), existing.employeeId(),
                    existing.trainingId(), status, existing.enrolledAt(), completedAt);
            return enrollmentRepository.save(updated);
        });
        if (result.isEmpty()) {
            log.warn("Enrollment not found for status update: id={}", id);
        } else {
            log.info("Enrollment status updated: id={}", id);
        }
        return result;
    }
}