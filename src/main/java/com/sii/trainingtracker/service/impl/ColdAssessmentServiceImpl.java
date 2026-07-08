package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.model.ColdAssessment;
import com.sii.trainingtracker.repository.ColdAssessmentRepository;
import com.sii.trainingtracker.service.ColdAssessmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ColdAssessmentServiceImpl implements ColdAssessmentService {

    private static final Logger log = LoggerFactory.getLogger(ColdAssessmentServiceImpl.class);

    private final ColdAssessmentRepository coldAssessmentRepository;

    public ColdAssessmentServiceImpl(ColdAssessmentRepository coldAssessmentRepository) {
        this.coldAssessmentRepository = coldAssessmentRepository;
    }

    @Override
    public List<ColdAssessment> getAll() {
        log.debug("Fetching all cold assessments");
        return coldAssessmentRepository.findAll();
    }

    @Override
    public Optional<ColdAssessment> getByEnrollmentId(String enrollmentId) {
        log.debug("Fetching cold assessment: enrollmentId={}", enrollmentId);
        return coldAssessmentRepository.findByEnrollmentId(enrollmentId);
    }

    @Override
    public ColdAssessment submit(ColdAssessment assessment) {
        log.info("Submitting cold assessment: enrollmentId={}", assessment.enrollmentId());
        ColdAssessment saved = coldAssessmentRepository.save(withSubmittedAt(assessment));
        log.info("Cold assessment submitted: id={}", saved.id());
        return saved;
    }

    private ColdAssessment withSubmittedAt(ColdAssessment a) {
        return new ColdAssessment(a.id(), a.enrollmentId(), a.assessmentDate(),
                a.trainingOrganization(), a.trainingTitle(), a.trainingDuration(),
                a.trainingDate(), a.location(),
                a.appliedKnowledge(), a.nonApplicationReasons(), a.otherReasonText(),
                a.usedMaterialsAfterTraining(), a.benefitsGained(), a.helpedDevelopSkills(),
                a.wantsAdditionalTraining(), a.employeeRemarks(), a.employeeSignature(),
                a.managerName(), a.trainingEffective(), a.ineffectiveReason(),
                a.managerRemarks(), a.managerSignature(), LocalDateTime.now());
    }
}