package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.dto.ModuleReviewDto;
import com.sii.trainingtracker.exception.ResourceNotFoundException;
import com.sii.trainingtracker.model.Module;
import com.sii.trainingtracker.repository.LessonRepository;
import com.sii.trainingtracker.repository.ModuleRepository;
import com.sii.trainingtracker.service.ModuleReviewService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ModuleReviewServiceImpl implements ModuleReviewService {

    private static final Logger log = LoggerFactory.getLogger(ModuleReviewServiceImpl.class);

    private final ModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;

    public ModuleReviewServiceImpl(ModuleRepository moduleRepository, LessonRepository lessonRepository) {
        this.moduleRepository = moduleRepository;
        this.lessonRepository = lessonRepository;
    }

    @Override
    public List<Module> getPendingReview() {
        return moduleRepository.findByPublishedFalse();
    }

    @Override
    public ModuleReviewDto getReviewContent(String moduleId) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));
        return new ModuleReviewDto(module, lessonRepository.findByModuleId(moduleId));
    }

    @Override
    public void publish(String moduleId) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));
        log.info("Publishing module: moduleId={}, title={}", moduleId, module.title());
        Module published = new Module(module.id(), module.courseId(), module.title(), module.order(),
                module.unlockRule(), module.lessonIds(), module.quiz(), true);
        moduleRepository.save(published);
    }
}
