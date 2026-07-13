package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.model.Module;
import com.sii.trainingtracker.model.UserProgress;
import com.sii.trainingtracker.repository.ModuleRepository;
import com.sii.trainingtracker.repository.UserProgressRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserProgressServiceImplTest {

    @Mock
    private UserProgressRepository userProgressRepository;
    @Mock
    private ModuleRepository moduleRepository;

    @InjectMocks
    private UserProgressServiceImpl userProgressService;

    private Module module1;
    private Module module2;
    private Module module3;

    @BeforeEach
    void setUp() {
        module1 = new Module("module-1", "course-1", "Module One", 0,
                new Module.UnlockRule(Module.UnlockRule.Type.PASS_PREVIOUS_MODULE, 0.8), List.of(), List.of(), true);
        module2 = new Module("module-2", "course-1", "Module Two", 1,
                new Module.UnlockRule(Module.UnlockRule.Type.PASS_PREVIOUS_MODULE, 0.8), List.of(), List.of(), true);
        module3 = new Module("module-3", "course-1", "Module Three", 2,
                new Module.UnlockRule(Module.UnlockRule.Type.PASS_PREVIOUS_MODULE, 0.8), List.of(), List.of(), true);
    }

    @Test
    void getOrCreate_noExistingProgress_createsFirstModuleInProgressRestLocked() {
        when(userProgressRepository.findByUserIdAndCourseId("user-1", "course-1")).thenReturn(Optional.empty());
        when(moduleRepository.findByCourseIdOrderByOrder("course-1")).thenReturn(List.of(module1, module2));
        when(userProgressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UserProgress progress = userProgressService.getOrCreate("user-1", "course-1");

        assertThat(progress.moduleProgress()).hasSize(2);
        assertThat(progress.moduleProgress().get(0).status()).isEqualTo(UserProgress.ModuleProgress.Status.IN_PROGRESS);
        assertThat(progress.moduleProgress().get(1).status()).isEqualTo(UserProgress.ModuleProgress.Status.LOCKED);
    }

    @Test
    void getOrCreate_existingProgressCoversAllModules_returnsAsIsWithoutSaving() {
        UserProgress.ModuleProgress mp1 = new UserProgress.ModuleProgress(
                "module-1", UserProgress.ModuleProgress.Status.PASSED, 1.0, 1);
        UserProgress.ModuleProgress mp2 = new UserProgress.ModuleProgress(
                "module-2", UserProgress.ModuleProgress.Status.IN_PROGRESS, 0.0, 0);
        UserProgress existing = new UserProgress("progress-1", "user-1", "course-1", List.of(mp1, mp2), null);

        when(userProgressRepository.findByUserIdAndCourseId("user-1", "course-1")).thenReturn(Optional.of(existing));
        when(moduleRepository.findByCourseIdOrderByOrder("course-1")).thenReturn(List.of(module1, module2));

        UserProgress progress = userProgressService.getOrCreate("user-1", "course-1");

        assertThat(progress).isSameAs(existing);
        verify(userProgressRepository, never()).save(any());
    }

    @Test
    void getOrCreate_newModuleAddedAfterPrecedingModulePassed_unlocksNewModuleInsteadOfLockingItForever() {
        // Regression test: a module ingested after the user's progress record was first
        // created used to stay LOCKED forever, even after the preceding module was passed,
        // because getOrCreate only built moduleProgress once and never reconciled it against
        // modules added later (e.g. by a subsequent re-ingestion run).
        UserProgress.ModuleProgress mp1 = new UserProgress.ModuleProgress(
                "module-1", UserProgress.ModuleProgress.Status.PASSED, 1.0, 1);
        UserProgress existing = new UserProgress("progress-1", "user-1", "course-1", List.of(mp1), null);

        when(userProgressRepository.findByUserIdAndCourseId("user-1", "course-1")).thenReturn(Optional.of(existing));
        when(moduleRepository.findByCourseIdOrderByOrder("course-1")).thenReturn(List.of(module1, module2));
        when(userProgressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UserProgress progress = userProgressService.getOrCreate("user-1", "course-1");

        assertThat(progress.moduleProgress()).hasSize(2);
        assertThat(progress.moduleProgress().get(1).moduleId()).isEqualTo("module-2");
        assertThat(progress.moduleProgress().get(1).status()).isEqualTo(UserProgress.ModuleProgress.Status.IN_PROGRESS);
    }

    @Test
    void getOrCreate_newModuleAddedButPrecedingModuleNotYetPassed_staysLocked() {
        UserProgress.ModuleProgress mp1 = new UserProgress.ModuleProgress(
                "module-1", UserProgress.ModuleProgress.Status.IN_PROGRESS, 0.0, 0);
        UserProgress existing = new UserProgress("progress-1", "user-1", "course-1", List.of(mp1), null);

        when(userProgressRepository.findByUserIdAndCourseId("user-1", "course-1")).thenReturn(Optional.of(existing));
        when(moduleRepository.findByCourseIdOrderByOrder("course-1")).thenReturn(List.of(module1, module2));
        when(userProgressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UserProgress progress = userProgressService.getOrCreate("user-1", "course-1");

        assertThat(progress.moduleProgress().get(1).status()).isEqualTo(UserProgress.ModuleProgress.Status.LOCKED);
    }

    @Test
    void getOrCreate_multipleNewModulesAdded_onlyImmediateNextUnlocks() {
        UserProgress.ModuleProgress mp1 = new UserProgress.ModuleProgress(
                "module-1", UserProgress.ModuleProgress.Status.PASSED, 1.0, 1);
        UserProgress existing = new UserProgress("progress-1", "user-1", "course-1", List.of(mp1), null);

        when(userProgressRepository.findByUserIdAndCourseId("user-1", "course-1")).thenReturn(Optional.of(existing));
        when(moduleRepository.findByCourseIdOrderByOrder("course-1")).thenReturn(List.of(module1, module2, module3));
        when(userProgressRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UserProgress progress = userProgressService.getOrCreate("user-1", "course-1");

        assertThat(progress.moduleProgress()).hasSize(3);
        assertThat(progress.moduleProgress().get(1).status()).isEqualTo(UserProgress.ModuleProgress.Status.IN_PROGRESS);
        assertThat(progress.moduleProgress().get(2).status()).isEqualTo(UserProgress.ModuleProgress.Status.LOCKED);
    }

    @Test
    void getModuleProgress_returnsLockedFallbackForUnknownModule() {
        UserProgress progress = new UserProgress("progress-1", "user-1", "course-1", List.of(), null);

        UserProgress.ModuleProgress result = userProgressService.getModuleProgress(progress, "unknown-module");

        assertThat(result.status()).isEqualTo(UserProgress.ModuleProgress.Status.LOCKED);
    }
}
