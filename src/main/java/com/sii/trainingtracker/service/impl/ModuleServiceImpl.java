package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.dto.ModuleQuizDto;
import com.sii.trainingtracker.dto.QuizQuestionPublicDto;
import com.sii.trainingtracker.exception.ModuleLockedException;
import com.sii.trainingtracker.exception.ResourceNotFoundException;
import com.sii.trainingtracker.model.Lesson;
import com.sii.trainingtracker.model.Module;
import com.sii.trainingtracker.model.UserProgress;
import com.sii.trainingtracker.repository.LessonRepository;
import com.sii.trainingtracker.repository.ModuleRepository;
import com.sii.trainingtracker.service.ModuleService;
import com.sii.trainingtracker.service.UserProgressService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class ModuleServiceImpl implements ModuleService {

    private static final Logger log = LoggerFactory.getLogger(ModuleServiceImpl.class);

    private final ModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final UserProgressService userProgressService;

    public ModuleServiceImpl(ModuleRepository moduleRepository,
                              LessonRepository lessonRepository,
                              UserProgressService userProgressService) {
        this.moduleRepository = moduleRepository;
        this.lessonRepository = lessonRepository;
        this.userProgressService = userProgressService;
    }

    @Override
    public List<Lesson> getLessonsForModule(String moduleId, String userId) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));

        UserProgress progress = userProgressService.getOrCreate(userId, module.courseId());
        UserProgress.ModuleProgress moduleProgress = userProgressService.getModuleProgress(progress, moduleId);

        if (moduleProgress.status() == UserProgress.ModuleProgress.Status.LOCKED) {
            log.warn("Denying access to locked module: moduleId={}, userId={}", moduleId, userId);
            throw new ModuleLockedException("Module is locked: " + moduleId);
        }

        return orderLessons(module, lessonRepository.findByModuleId(moduleId));
    }

    /** Sorts lessons to match module.lessonIds() order; unlisted lessons (legacy data) sort last. */
    static List<Lesson> orderLessons(Module module, List<Lesson> lessons) {
        List<String> order = module.lessonIds();
        return lessons.stream()
                .sorted(Comparator.comparingInt(l -> {
                    int idx = order.indexOf(l.id());
                    return idx < 0 ? Integer.MAX_VALUE : idx;
                }))
                .toList();
    }

    @Override
    public ModuleQuizDto getModuleQuiz(String moduleId, String userId) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));

        UserProgress progress = userProgressService.getOrCreate(userId, module.courseId());
        UserProgress.ModuleProgress moduleProgress = userProgressService.getModuleProgress(progress, moduleId);

        if (moduleProgress.status() == UserProgress.ModuleProgress.Status.LOCKED) {
            log.warn("Denying quiz access for locked module: moduleId={}, userId={}", moduleId, userId);
            throw new ModuleLockedException("Module is locked: " + moduleId);
        }

        List<QuizQuestionPublicDto> quiz = module.quiz().stream()
                .map(q -> new QuizQuestionPublicDto(q.question(), q.type().name(), q.options()))
                .toList();

        return new ModuleQuizDto(module.id(), module.title(), quiz);
    }
}
