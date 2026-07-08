package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.dto.AdminOverviewRowDto;
import com.sii.trainingtracker.dto.EmployeeTrainingHistoryDto;
import com.sii.trainingtracker.dto.TrainingSummaryDto;
import com.sii.trainingtracker.exception.ResourceNotFoundException;
import com.sii.trainingtracker.model.*;
import com.sii.trainingtracker.repository.*;
import com.sii.trainingtracker.service.ReportingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportingServiceImpl implements ReportingService {

    private static final Logger log = LoggerFactory.getLogger(ReportingServiceImpl.class);

    private final TrainingRepository trainingRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final HotAssessmentRepository hotAssessmentRepository;
    private final ColdAssessmentRepository coldAssessmentRepository;
    private final EmployeeRepository employeeRepository;

    public ReportingServiceImpl(TrainingRepository trainingRepository,
                                EnrollmentRepository enrollmentRepository,
                                HotAssessmentRepository hotAssessmentRepository,
                                ColdAssessmentRepository coldAssessmentRepository,
                                EmployeeRepository employeeRepository) {
        this.trainingRepository = trainingRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.hotAssessmentRepository = hotAssessmentRepository;
        this.coldAssessmentRepository = coldAssessmentRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public TrainingSummaryDto getTrainingSummary(String trainingId) {
        log.info("Generating training summary: trainingId={}", trainingId);
        Training training = trainingRepository.findById(trainingId)
                .orElseThrow(() -> new ResourceNotFoundException("Training", trainingId));

        List<Enrollment> enrollments = enrollmentRepository.findByTrainingId(trainingId);
        long total = enrollments.size();
        long completed = enrollments.stream()
                .filter(e -> e.status() == Enrollment.Status.COMPLETED)
                .count();

        List<String> enrollmentIds = enrollments.stream().map(Enrollment::id).toList();

        List<HotAssessment> hotAssessments = hotAssessmentRepository.findAll().stream()
                .filter(h -> enrollmentIds.contains(h.enrollmentId()))
                .toList();

        List<ColdAssessment> coldAssessments = coldAssessmentRepository.findAll().stream()
                .filter(c -> enrollmentIds.contains(c.enrollmentId()))
                .toList();

        Double avgTrainerScore = average(hotAssessments.stream()
                .map(HotAssessment::overallTrainerScore).toList());
        Double avgTrainingScore = average(hotAssessments.stream()
                .map(HotAssessment::overallTrainingScore).toList());

        long appliedCount = coldAssessments.stream()
                .filter(c -> Boolean.TRUE.equals(c.appliedKnowledge())).count();
        Double appliedRate = coldAssessments.isEmpty() ? null
                : (appliedCount * 100.0) / coldAssessments.size();

        Map<String, Long> reasonBreakdown = coldAssessments.stream()
                .filter(c -> c.nonApplicationReasons() != null)
                .flatMap(c -> c.nonApplicationReasons().stream())
                .collect(Collectors.groupingBy(Enum::name, Collectors.counting()));

        log.info("Training summary generated: trainingId={}, total={}, completed={}", trainingId, total, completed);
        return new TrainingSummaryDto(
                trainingId,
                training.heading(),
                total,
                completed,
                total == 0 ? 0.0 : (completed * 100.0) / total,
                hotAssessments.size(),
                coldAssessments.size(),
                avgTrainerScore,
                avgTrainingScore,
                appliedRate,
                reasonBreakdown
        );
    }

    @Override
    public List<EmployeeTrainingHistoryDto> getEmployeeHistory(String employeeId) {
        log.info("Generating employee history: employeeId={}", employeeId);
        List<Enrollment> enrollments = enrollmentRepository.findByEmployeeId(employeeId);

        List<EmployeeTrainingHistoryDto> result = enrollments.stream().map(enrollment -> {
            Training training = trainingRepository.findById(enrollment.trainingId()).orElse(null);
            HotAssessment hot = hotAssessmentRepository.findByEnrollmentId(enrollment.id()).orElse(null);
            ColdAssessment cold = coldAssessmentRepository.findByEnrollmentId(enrollment.id()).orElse(null);
            return new EmployeeTrainingHistoryDto(enrollment, training, hot, cold);
        }).toList();

        log.info("Employee history generated: employeeId={}, enrollments={}", employeeId, result.size());
        return result;
    }

    @Override
    public List<AdminOverviewRowDto> getFullOverview() {
        log.info("Generating full admin overview");
        List<Enrollment> enrollments = enrollmentRepository.findAll();
        Map<String, Employee> employeesById = employeeRepository.findAll().stream()
                .collect(Collectors.toMap(Employee::id, e -> e));
        Map<String, Training> trainingsById = trainingRepository.findAll().stream()
                .collect(Collectors.toMap(Training::id, t -> t));

        List<AdminOverviewRowDto> result = enrollments.stream().map(enrollment -> {
            Employee employee = employeesById.get(enrollment.employeeId());
            Training training = trainingsById.get(enrollment.trainingId());
            HotAssessment hot = hotAssessmentRepository.findByEnrollmentId(enrollment.id()).orElse(null);
            ColdAssessment cold = coldAssessmentRepository.findByEnrollmentId(enrollment.id()).orElse(null);
            return new AdminOverviewRowDto(enrollment, employee, training, hot, cold);
        }).toList();

        log.info("Full overview generated: rows={}", result.size());
        return result;
    }

    private Double average(List<Integer> values) {
        List<Integer> nonNull = values.stream().filter(v -> v != null).toList();
        if (nonNull.isEmpty()) return null;
        return nonNull.stream().mapToInt(Integer::intValue).average().orElse(0.0);
    }
}