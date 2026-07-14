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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

        teamAccessService.checkAccessAny(userId, resolveTeams(course));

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
            Map<String, Course> deduped = new LinkedHashMap<>();
            for (Course c : courseRepository.findByTeam(team)) {
                deduped.put(c.id(), c);
            }
            for (Course c : courseRepository.findByTeamsContaining(team)) {
                deduped.put(c.id(), c);
            }
            return deduped.values().stream()
                    .map(course -> new CourseSummaryDto(course.id(), course.title(), course.team()))
                    .toList();
        }

        return courseRepository.findAll().stream()
                .filter(course -> isAccessible(userId, resolveTeams(course)))
                .map(course -> new CourseSummaryDto(course.id(), course.title(), course.team()))
                .toList();
    }

    private List<String> resolveTeams(Course course) {
        if (course.teams() != null && !course.teams().isEmpty()) {
            return course.teams();
        }
        return course.team() != null ? List.of(course.team()) : List.of();
    }

    private boolean isAccessible(String userId, List<String> teams) {
        try {
            teamAccessService.checkAccessAny(userId, teams);
            return true;
        } catch (TeamAccessException e) {
            return false;
        }
    }
}
