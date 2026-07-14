package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.model.Module;
import com.sii.trainingtracker.model.UserProgress;
import com.sii.trainingtracker.repository.ModuleRepository;
import com.sii.trainingtracker.repository.UserProgressRepository;
import com.sii.trainingtracker.service.UserProgressService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class UserProgressServiceImpl implements UserProgressService {

    private static final Logger log = LoggerFactory.getLogger(UserProgressServiceImpl.class);

    private final UserProgressRepository userProgressRepository;
    private final ModuleRepository moduleRepository;

    public UserProgressServiceImpl(UserProgressRepository userProgressRepository,
                                    ModuleRepository moduleRepository) {
        this.userProgressRepository = userProgressRepository;
        this.moduleRepository = moduleRepository;
    }

    @Override
    public UserProgress getOrCreate(String userId, String courseId) {
        List<Module> modules = moduleRepository.findByCourseIdOrderByOrder(courseId);
        Optional<UserProgress> existing = userProgressRepository.findByUserIdAndCourseId(userId, courseId);

        if (existing.isPresent()) {
            return reconcileWithCurrentModules(existing.get(), modules);
        }

        log.info("Creating new progress record: userId={}, courseId={}", userId, courseId);
        List<UserProgress.ModuleProgress> moduleProgress = new ArrayList<>();
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            UserProgress.ModuleProgress.Status status = i == 0
                    ? UserProgress.ModuleProgress.Status.IN_PROGRESS
                    : UserProgress.ModuleProgress.Status.LOCKED;
            moduleProgress.add(new UserProgress.ModuleProgress(module.id(), status, 0.0, 0));
        }

        UserProgress progress = new UserProgress(null, userId, courseId, moduleProgress, Instant.now());
        return userProgressRepository.save(progress);
    }

    @Override
    public List<UserProgress> listByUser(String userId) {
        return userProgressRepository.findByUserId(userId);
    }

    /**
     * Appends progress entries for any course modules created after this user's progress
     * record was first saved (e.g. a later re-ingestion added new modules). A newly-appended
     * module starts IN_PROGRESS if the module immediately before it (in course order) is
     * already PASSED, otherwise LOCKED - so passing an old module retroactively unlocks a
     * newly ingested next module instead of leaving it permanently locked.
     */
    private UserProgress reconcileWithCurrentModules(UserProgress progress, List<Module> modules) {
        List<UserProgress.ModuleProgress> known = progress.moduleProgress();
        List<String> knownIds = known.stream().map(UserProgress.ModuleProgress::moduleId).toList();

        List<Module> missing = modules.stream().filter(m -> !knownIds.contains(m.id())).toList();
        if (missing.isEmpty()) {
            return progress;
        }

        log.info("Reconciling progress with {} newly added module(s): userId={}, courseId={}",
                missing.size(), progress.userId(), progress.courseId());

        List<UserProgress.ModuleProgress> updated = new ArrayList<>(known);
        for (Module module : missing) {
            UserProgress.ModuleProgress.Status status = precedingModulePassed(module, modules, updated)
                    ? UserProgress.ModuleProgress.Status.IN_PROGRESS
                    : UserProgress.ModuleProgress.Status.LOCKED;
            updated.add(new UserProgress.ModuleProgress(module.id(), status, 0.0, 0));
        }

        UserProgress reconciled = new UserProgress(
                progress.id(), progress.userId(), progress.courseId(), updated, progress.lastActivityAt());
        return userProgressRepository.save(reconciled);
    }

    private boolean precedingModulePassed(Module module, List<Module> modulesInOrder,
                                           List<UserProgress.ModuleProgress> progressSoFar) {
        int index = -1;
        for (int i = 0; i < modulesInOrder.size(); i++) {
            if (modulesInOrder.get(i).id().equals(module.id())) {
                index = i;
                break;
            }
        }
        if (index <= 0) {
            return true;
        }
        String previousModuleId = modulesInOrder.get(index - 1).id();
        return progressSoFar.stream()
                .filter(mp -> mp.moduleId().equals(previousModuleId))
                .findFirst()
                .map(mp -> mp.status() == UserProgress.ModuleProgress.Status.PASSED)
                .orElse(false);
    }

    @Override
    public UserProgress.ModuleProgress getModuleProgress(UserProgress progress, String moduleId) {
        return progress.moduleProgress().stream()
                .filter(mp -> mp.moduleId().equals(moduleId))
                .findFirst()
                .orElse(new UserProgress.ModuleProgress(moduleId, UserProgress.ModuleProgress.Status.LOCKED, 0.0, 0));
    }
}
