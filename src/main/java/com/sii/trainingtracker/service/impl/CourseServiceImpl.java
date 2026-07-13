package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.dto.CourseDetailDto;
import com.sii.trainingtracker.dto.CourseSummaryDto;
import com.sii.trainingtracker.dto.ModuleSummaryDto;
import com.sii.trainingtracker.exception.ResourceNotFoundException;
import com.sii.trainingtracker.exception.TeamAccessException;
import com.sii.trainingtracker.model.Course;
import com.sii.trainingtracker.model.Module;
import com.sii.trainingtracker.model.UserProgress;
import com.sii.trainingtracker.repository.CourseRepository;
import com.sii.trainingtracker.repository.ModuleRepository;
import com.sii.trainingtracker.service.CourseService;
import com.sii.trainingtracker.service.TeamAccessService;
import com.sii.trainingtracker.service.UserProgressService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseServiceImpl implements CourseService {

    private static final Logger log = LoggerFactory.getLogger(CourseServiceImpl.class);

    private final CourseRepository courseRepository;
    private final ModuleRepository moduleRepository;
    private final UserProgressService userProgressService;
    private final TeamAccessService teamAccessService;

    public CourseServiceImpl(CourseRepository courseRepository,
                              ModuleRepository moduleRepository,
                              UserProgressService userProgressService,
                              TeamAccessService teamAccessService) {
        this.courseRepository = courseRepository;
        this.moduleRepository = moduleRepository;
        this.userProgressService = userProgressService;
        this.teamAccessService = teamAccessService;
    }

    @Override
    public CourseDetailDto getCourseDetail(String courseId, String userId) {
        log.debug("Fetching course detail: courseId={}, userId={}", courseId, userId);
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course", courseId));

        teamAccessService.checkAccess(userId, course.team());

        List<Module> modules = moduleRepository.findByCourseIdOrderByOrder(courseId).stream()
                .filter(Module::published)
                .toList();

        UserProgress progress = userProgressService.getOrCreate(userId, courseId);

        List<ModuleSummaryDto> moduleSummaries = modules.stream()
                .map(module -> {
                    UserProgress.ModuleProgress mp = userProgressService.getModuleProgress(progress, module.id());
                    return new ModuleSummaryDto(
                            module.id(),
                            module.title(),
                            module.order(),
                            mp.status().name(),
                            mp.bestScore()
                    );
                })
                .toList();

        return new CourseDetailDto(course.id(), course.title(), moduleSummaries);
    }

    @Override
    public List<CourseSummaryDto> listCourses(String team, String userId) {
        if (team != null && !team.isBlank()) {
            teamAccessService.checkAccess(userId, team);
            return courseRepository.findByTeam(team).stream()
                    .map(course -> new CourseSummaryDto(course.id(), course.title(), course.team()))
                    .toList();
        }

        return courseRepository.findAll().stream()
                .filter(course -> isAccessible(userId, course.team()))
                .map(course -> new CourseSummaryDto(course.id(), course.title(), course.team()))
                .toList();
    }

    private boolean isAccessible(String userId, String team) {
        try {
            teamAccessService.checkAccess(userId, team);
            return true;
        } catch (TeamAccessException e) {
            return false;
        }
    }
}
