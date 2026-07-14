package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.client.PythonAiServiceClient;
import com.sii.trainingtracker.dto.AuthoredCourseDto;
import com.sii.trainingtracker.dto.CreateCourseRequest;
import com.sii.trainingtracker.exception.BadRequestException;
import com.sii.trainingtracker.exception.ResourceNotFoundException;
import com.sii.trainingtracker.model.Course;
import com.sii.trainingtracker.model.DocumentChunk;
import com.sii.trainingtracker.model.Lesson;
import com.sii.trainingtracker.model.Module;
import com.sii.trainingtracker.repository.CourseRepository;
import com.sii.trainingtracker.repository.DocumentChunkRepository;
import com.sii.trainingtracker.repository.LessonRepository;
import com.sii.trainingtracker.repository.ModuleRepository;
import com.sii.trainingtracker.repository.UserProgressRepository;
import com.sii.trainingtracker.service.CourseAuthoringService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class CourseAuthoringServiceImpl implements CourseAuthoringService {

    private static final Logger log = LoggerFactory.getLogger(CourseAuthoringServiceImpl.class);
    private static final Pattern NON_ALPHANUMERIC = Pattern.compile("[^a-z0-9]+");

    private final CourseRepository courseRepository;
    private final ModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final UserProgressRepository userProgressRepository;
    private final DocumentChunkRepository documentChunkRepository;
    private final PythonAiServiceClient pythonAiServiceClient;

    public CourseAuthoringServiceImpl(CourseRepository courseRepository, ModuleRepository moduleRepository,
                                       LessonRepository lessonRepository, UserProgressRepository userProgressRepository,
                                       DocumentChunkRepository documentChunkRepository,
                                       PythonAiServiceClient pythonAiServiceClient) {
        this.courseRepository = courseRepository;
        this.moduleRepository = moduleRepository;
        this.lessonRepository = lessonRepository;
        this.userProgressRepository = userProgressRepository;
        this.documentChunkRepository = documentChunkRepository;
        this.pythonAiServiceClient = pythonAiServiceClient;
    }

    @Override
    public List<AuthoredCourseDto> listAuthoredCourses(String createdBy) {
        return courseRepository.findAll().stream()
                .filter(course -> createdBy == null || createdBy.isBlank() || createdBy.equals(course.createdBy()))
                .map(this::toAuthoredCourse)
                .toList();
    }

    private AuthoredCourseDto toAuthoredCourse(Course course) {
        List<Module> modules = moduleRepository.findByCourseIdOrderByOrder(course.id());
        int publishedCount = (int) modules.stream().filter(Module::published).count();
        int lessonCount = modules.stream().mapToInt(m -> m.lessonIds().size()).sum();
        String status = !modules.isEmpty() && publishedCount == modules.size() ? "PUBLISHED" : "DRAFT";
        return new AuthoredCourseDto(
                course.id(),
                course.title(),
                course.team(),
                course.createdBy(),
                status,
                modules.size(),
                publishedCount,
                lessonCount,
                course.category(),
                course.difficulty(),
                course.description(),
                course.estimatedDurationMinutes(),
                course.tags(),
                course.thumbnailUrl(),
                resolveTeams(course),
                course.scheduledPublishAt()
        );
    }

    /** Courses created before the teams list existed only have `team` set; treat that as [team]. */
    private List<String> resolveTeams(Course course) {
        if (course.teams() != null && !course.teams().isEmpty()) {
            return course.teams();
        }
        return course.team() != null ? List.of(course.team()) : List.of();
    }

    @Override
    public AuthoredCourseDto createCourseShell(CreateCourseRequest request, String createdBy) {
        String courseId = slugify(request.team()) + "-" + slugify(request.title());
        if (courseRepository.existsById(courseId)) {
            throw new BadRequestException("A course with this team and title already exists");
        }
        Course course = new Course(courseId, request.title(), List.of(), request.team(), createdBy,
                request.category(), request.difficulty(), request.description(),
                request.estimatedDurationMinutes(), request.tags(), request.thumbnailUrl(),
                List.of(request.team()), null);
        courseRepository.save(course);
        log.info("Created course shell: id={}, title={}, team={}, createdBy={}", courseId, request.title(),
                request.team(), createdBy);
        return toAuthoredCourse(course);
    }

    @Override
    public AuthoredCourseDto assignTeams(String courseId, List<String> teams) {
        Course course = requireCourse(courseId);
        if (teams == null || teams.isEmpty()) {
            throw new BadRequestException("teams must contain at least one team");
        }
        List<String> merged = new ArrayList<>(new LinkedHashSet<>(teams));
        if (!merged.contains(course.team())) {
            merged.add(0, course.team());
        }
        Course updated = new Course(course.id(), course.title(), course.moduleOrder(), course.team(),
                course.createdBy(), course.category(), course.difficulty(), course.description(),
                course.estimatedDurationMinutes(), course.tags(), course.thumbnailUrl(), merged,
                course.scheduledPublishAt());
        courseRepository.save(updated);
        log.info("Assigned teams for course {}: {}", courseId, merged);
        return toAuthoredCourse(updated);
    }

    private String slugify(String value) {
        if (value == null) {
            return "course";
        }
        String slug = NON_ALPHANUMERIC.matcher(value.trim().toLowerCase()).replaceAll("-");
        slug = slug.replaceAll("^-+|-+$", "");
        return slug.isBlank() ? "course" : slug;
    }

    @Override
    public List<Module> getCourseModules(String courseId) {
        requireCourse(courseId);
        return moduleRepository.findByCourseIdOrderByOrder(courseId);
    }

    @Override
    public void reorderModules(String courseId, List<String> moduleIds) {
        Course course = requireCourse(courseId);
        List<Module> modules = moduleRepository.findByCourseIdOrderByOrder(courseId);

        Set<String> existingIds = new HashSet<>(modules.stream().map(Module::id).toList());
        if (moduleIds == null || moduleIds.size() != existingIds.size() || !existingIds.equals(new HashSet<>(moduleIds))) {
            throw new BadRequestException("moduleIds must contain exactly the ids of this course's modules");
        }

        log.info("Reordering modules for course {}: {}", courseId, moduleIds);
        for (Module module : modules) {
            int newOrder = moduleIds.indexOf(module.id()) + 1;
            if (newOrder != module.order()) {
                moduleRepository.save(new Module(module.id(), module.courseId(), module.title(), newOrder,
                        module.unlockRule(), module.lessonIds(), module.quiz(), module.published()));
            }
        }
        courseRepository.save(new Course(course.id(), course.title(), moduleIds, course.team(), course.createdBy(),
                course.category(), course.difficulty(), course.description(), course.estimatedDurationMinutes(),
                course.tags(), course.thumbnailUrl(), course.teams(), course.scheduledPublishAt()));
    }

    @Override
    public void publishCourse(String courseId) {
        Course course = requireCourse(courseId);
        List<Module> modules = moduleRepository.findByCourseIdOrderByOrder(courseId);
        if (modules.isEmpty()) {
            throw new BadRequestException("Course has no modules to publish");
        }
        log.info("Publishing course {} ({} modules)", courseId, modules.size());
        for (Module module : modules) {
            if (!module.published()) {
                moduleRepository.save(new Module(module.id(), module.courseId(), module.title(), module.order(),
                        module.unlockRule(), module.lessonIds(), module.quiz(), true));
            }
        }
        if (course.scheduledPublishAt() != null) {
            courseRepository.save(new Course(course.id(), course.title(), course.moduleOrder(), course.team(),
                    course.createdBy(), course.category(), course.difficulty(), course.description(),
                    course.estimatedDurationMinutes(), course.tags(), course.thumbnailUrl(), course.teams(), null));
        }
    }

    @Override
    public AuthoredCourseDto schedulePublish(String courseId, Instant publishAt) {
        Course course = requireCourse(courseId);
        if (publishAt == null) {
            throw new BadRequestException("publishAt is required");
        }
        if (!publishAt.isAfter(Instant.now())) {
            throw new BadRequestException("publishAt must be in the future");
        }
        Course updated = new Course(course.id(), course.title(), course.moduleOrder(), course.team(),
                course.createdBy(), course.category(), course.difficulty(), course.description(),
                course.estimatedDurationMinutes(), course.tags(), course.thumbnailUrl(), course.teams(), publishAt);
        courseRepository.save(updated);
        log.info("Scheduled publish for course {} at {}", courseId, publishAt);
        return toAuthoredCourse(updated);
    }

    @Override
    public AuthoredCourseDto cancelScheduledPublish(String courseId) {
        Course course = requireCourse(courseId);
        Course updated = new Course(course.id(), course.title(), course.moduleOrder(), course.team(),
                course.createdBy(), course.category(), course.difficulty(), course.description(),
                course.estimatedDurationMinutes(), course.tags(), course.thumbnailUrl(), course.teams(), null);
        courseRepository.save(updated);
        log.info("Cancelled scheduled publish for course {}", courseId);
        return toAuthoredCourse(updated);
    }

    @Override
    public void publishDueScheduledCourses() {
        List<Course> due = courseRepository.findByScheduledPublishAtBefore(Instant.now());
        for (Course course : due) {
            try {
                publishCourse(course.id());
                log.info("Auto-published scheduled course {}", course.id());
            } catch (Exception e) {
                log.error("Failed to auto-publish scheduled course {}", course.id(), e);
            }
        }
    }

    @Override
    public void deleteCourse(String courseId, boolean force) {
        requireCourse(courseId);

        long progressCount = userProgressRepository.findByCourseId(courseId).size();
        if (progressCount > 0 && !force) {
            throw new BadRequestException(
                    "%d learner(s) have progress on this course. Pass force=true to delete anyway."
                            .formatted(progressCount));
        }

        List<Module> modules = moduleRepository.findByCourseIdOrderByOrder(courseId);
        List<String> moduleIds = modules.stream().map(Module::id).toList();
        List<Lesson> doomedLessons = moduleIds.isEmpty() ? List.of() : lessonRepository.findByModuleIdIn(moduleIds);

        log.info("Deleting course {}: {} module(s), {} learner progress record(s) (force={})",
                courseId, moduleIds.size(), progressCount, force);

        if (!moduleIds.isEmpty()) {
            lessonRepository.deleteByModuleIdIn(moduleIds);
        }
        moduleRepository.deleteByCourseId(courseId);
        userProgressRepository.deleteByCourseId(courseId);
        courseRepository.deleteById(courseId);

        purgeOrphanedSourceDocuments(doomedLessons);
    }

    /** Ingested source content (document_chunks/source_documents in Mongo, vectors in
     * Qdrant) is shared across courses/lessons, not owned by any one course — so it's only
     * safe to purge a source document once no surviving lesson references any of its chunks. */
    private void purgeOrphanedSourceDocuments(List<Lesson> doomedLessons) {
        Set<String> doomedChunkIds = doomedLessons.stream()
                .flatMap(lesson -> lesson.sourceChunkIds() == null ? List.<String>of().stream() : lesson.sourceChunkIds().stream())
                .collect(Collectors.toSet());
        if (doomedChunkIds.isEmpty()) {
            return;
        }

        Set<String> candidateSourceDocIds = documentChunkRepository.findAllById(doomedChunkIds).stream()
                .map(DocumentChunk::sourceDocumentId)
                .collect(Collectors.toSet());
        if (candidateSourceDocIds.isEmpty()) {
            return;
        }

        Set<String> stillReferencedChunkIds = lessonRepository.findAll().stream()
                .flatMap(lesson -> lesson.sourceChunkIds() == null ? List.<String>of().stream() : lesson.sourceChunkIds().stream())
                .collect(Collectors.toSet());
        Set<String> stillReferencedSourceDocIds = documentChunkRepository.findAllById(stillReferencedChunkIds).stream()
                .map(DocumentChunk::sourceDocumentId)
                .collect(Collectors.toSet());

        List<String> orphanedSourceDocIds = candidateSourceDocIds.stream()
                .filter(id -> !stillReferencedSourceDocIds.contains(id))
                .toList();
        if (orphanedSourceDocIds.isEmpty()) {
            return;
        }

        log.info("Purging orphaned source documents (no remaining lessons reference them): {}", orphanedSourceDocIds);
        try {
            List<String> purged = pythonAiServiceClient.purgeSourceDocuments(orphanedSourceDocIds);
            log.info("Purged {} source document(s) and their vectors", purged.size());
        } catch (Exception e) {
            log.warn("Failed to purge orphaned source documents (course deletion already completed): {}",
                    orphanedSourceDocIds, e);
        }
    }

    private Course requireCourse(String courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course", courseId));
    }
}
