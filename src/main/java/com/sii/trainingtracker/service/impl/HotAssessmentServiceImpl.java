package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.model.HotAssessment;
import com.sii.trainingtracker.repository.HotAssessmentRepository;
import com.sii.trainingtracker.service.HotAssessmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class HotAssessmentServiceImpl implements HotAssessmentService {

    private static final Logger log = LoggerFactory.getLogger(HotAssessmentServiceImpl.class);

    private final HotAssessmentRepository hotAssessmentRepository;

    public HotAssessmentServiceImpl(HotAssessmentRepository hotAssessmentRepository) {
        this.hotAssessmentRepository = hotAssessmentRepository;
    }

    @Override
    public List<HotAssessment> getAll() {
        log.debug("Fetching all hot assessments");
        return hotAssessmentRepository.findAll();
    }

    @Override
    public Optional<HotAssessment> getByEnrollmentId(String enrollmentId) {
        log.debug("Fetching hot assessment: enrollmentId={}", enrollmentId);
        return hotAssessmentRepository.findByEnrollmentId(enrollmentId);
    }

    @Override
    public HotAssessment submit(HotAssessment assessment) {
        log.info("Submitting hot assessment: enrollmentId={}", assessment.enrollmentId());
        HotAssessment saved = hotAssessmentRepository.save(withSubmittedAt(assessment));
        log.info("Hot assessment submitted: id={}", saved.id());
        return saved;
    }

    private HotAssessment withSubmittedAt(HotAssessment a) {
        return new HotAssessment(a.id(), a.enrollmentId(), a.trainerName(), a.trainingDate(),
                a.receptionFacilitiesRating(), a.equipmentRating(), a.equipmentNotApplicable(),
                a.courseMaterialsRating(), a.courseDurationRating(), a.coursePacingRating(),
                a.practicalWorkDurationRating(), a.practicalWorkPreference(),
                a.trainerSkillsRating(), a.exerciseChoiceRating(),
                a.prerequisitesText(), a.hadPrerequisites(), a.prerequisiteGapImpact(),
                a.metExpectations(), a.wantsAdditionalTraining(), a.additionalTrainingTopic(),
                a.overallTrainerScore(), a.overallTrainingScore(), a.specificRemarks(),
                LocalDateTime.now());
    }
}