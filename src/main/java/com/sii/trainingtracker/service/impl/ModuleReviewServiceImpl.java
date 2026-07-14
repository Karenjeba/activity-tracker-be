package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.client.PythonAiServiceClient;
import com.sii.trainingtracker.client.RegeneratedLesson;
import com.sii.trainingtracker.client.RegeneratedQuizQuestion;
import com.sii.trainingtracker.dto.ModuleReviewDto;
import com.sii.trainingtracker.exception.BadRequestException;
import com.sii.trainingtracker.exception.ResourceNotFoundException;
import com.sii.trainingtracker.model.DocumentChunk;
import com.sii.trainingtracker.model.Lesson;
import com.sii.trainingtracker.model.Module;
import com.sii.trainingtracker.repository.DocumentChunkRepository;
import com.sii.trainingtracker.repository.LessonRepository;
import com.sii.trainingtracker.repository.ModuleRepository;
import com.sii.trainingtracker.service.ModuleReviewService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class ModuleReviewServiceImpl implements ModuleReviewService {

    private static final Logger log = LoggerFactory.getLogger(ModuleReviewServiceImpl.class);

    private final ModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;
    private final DocumentChunkRepository documentChunkRepository;
    private final PythonAiServiceClient pythonAiServiceClient;

    public ModuleReviewServiceImpl(ModuleRepository moduleRepository, LessonRepository lessonRepository,
                                    DocumentChunkRepository documentChunkRepository,
                                    PythonAiServiceClient pythonAiServiceClient) {
        this.moduleRepository = moduleRepository;
        this.lessonRepository = lessonRepository;
        this.documentChunkRepository = documentChunkRepository;
        this.pythonAiServiceClient = pythonAiServiceClient;
    }

    @Override
    public List<Module> getPendingReview() {
        return moduleRepository.findByPublishedFalse();
    }

    @Override
    public ModuleReviewDto getReviewContent(String moduleId) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));
        List<Lesson> lessons = ModuleServiceImpl.orderLessons(module, lessonRepository.findByModuleId(moduleId));
        return new ModuleReviewDto(module, lessons);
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

    @Override
    public void renameModule(String moduleId, String title) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));
        if (title == null || title.isBlank()) {
            throw new BadRequestException("Module title must not be blank");
        }
        log.info("Renaming module: moduleId={}, title={}", moduleId, title);
        moduleRepository.save(new Module(module.id(), module.courseId(), title.trim(), module.order(),
                module.unlockRule(), module.lessonIds(), module.quiz(), module.published()));
    }

    @Override
    public void reorderLessons(String moduleId, List<String> lessonIds) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));

        Set<String> existingIds = new HashSet<>(module.lessonIds());
        if (lessonIds == null || lessonIds.size() != existingIds.size() || !existingIds.equals(new HashSet<>(lessonIds))) {
            throw new BadRequestException("lessonIds must contain exactly the ids of this module's lessons");
        }

        log.info("Reordering lessons for module {}: {}", moduleId, lessonIds);
        moduleRepository.save(new Module(module.id(), module.courseId(), module.title(), module.order(),
                module.unlockRule(), lessonIds, module.quiz(), module.published()));
    }

    @Override
    public void updateQuiz(String moduleId, List<Module.QuizQuestion> quiz) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));
        if (quiz == null) {
            throw new BadRequestException("Quiz must not be null");
        }
        for (Module.QuizQuestion q : quiz) {
            if (q.question() == null || q.question().isBlank()) {
                throw new BadRequestException("Quiz questions must not be blank");
            }
            if (q.type() == Module.QuizQuestion.QuestionType.MCQ
                    && (q.options() == null || q.options().size() < 2
                        || q.correctIndex() < 0 || q.correctIndex() >= q.options().size())) {
                throw new BadRequestException("MCQ questions need at least 2 options and a valid correctIndex");
            }
        }
        log.info("Updating quiz: moduleId={}, questions={}", moduleId, quiz.size());
        moduleRepository.save(new Module(module.id(), module.courseId(), module.title(), module.order(),
                module.unlockRule(), module.lessonIds(), quiz, module.published()));
    }

    @Override
    public void updateLesson(String lessonId, String title, String summary, String difficulty, List<String> bulletPoints) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson", lessonId));
        if (title == null || title.isBlank()) {
            throw new BadRequestException("Lesson title must not be blank");
        }
        log.info("Updating lesson: lessonId={}, title={}", lessonId, title);
        lessonRepository.save(new Lesson(lesson.id(), lesson.moduleId(), title.trim(),
                lesson.sourceChunkIds(), summary, difficulty, bulletPoints));
    }

    @Override
    public void regenerateLesson(String lessonId, String instruction) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson", lessonId));
        if (lesson.sourceChunkIds() == null || lesson.sourceChunkIds().isEmpty()) {
            throw new BadRequestException("Lesson has no source content to regenerate from");
        }

        List<DocumentChunk> chunks = documentChunkRepository.findAllById(lesson.sourceChunkIds());
        if (chunks.isEmpty()) {
            throw new BadRequestException("Lesson's source content is no longer available");
        }
        String heading = chunks.get(0).heading();
        String text = chunks.stream().map(DocumentChunk::text).reduce((a, b) -> a + "\n\n" + b).orElse("");

        log.info("Regenerating lesson via AI: lessonId={}, instruction={}", lessonId, instruction);
        RegeneratedLesson regenerated = pythonAiServiceClient.regenerateLesson(heading, text, instruction);

        lessonRepository.save(new Lesson(lesson.id(), lesson.moduleId(), regenerated.title(),
                lesson.sourceChunkIds(), regenerated.summary(), regenerated.difficulty(), regenerated.bulletPoints()));
    }

    @Override
    public void regenerateQuizQuestion(String moduleId, int questionIndex, String instruction) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Module", moduleId));
        if (questionIndex < 0 || questionIndex >= module.quiz().size()) {
            throw new BadRequestException("Invalid question index: " + questionIndex);
        }

        List<Lesson> lessons = lessonRepository.findAllById(module.lessonIds());
        List<String> summaries = lessons.stream().map(Lesson::summary).toList();
        String currentQuestion = module.quiz().get(questionIndex).question();

        log.info("Regenerating quiz question via AI: moduleId={}, questionIndex={}, instruction={}",
                moduleId, questionIndex, instruction);
        RegeneratedQuizQuestion regenerated = pythonAiServiceClient.regenerateQuizQuestion(
                module.title(), summaries, currentQuestion, instruction);

        Module.QuizQuestion.QuestionType type = Module.QuizQuestion.QuestionType.valueOf(regenerated.type());
        Module.QuizQuestion newQuestion = new Module.QuizQuestion(regenerated.question(), type,
                regenerated.options(), regenerated.correctIndex(), regenerated.modelAnswer(), regenerated.explanation());

        List<Module.QuizQuestion> updatedQuiz = new ArrayList<>(module.quiz());
        updatedQuiz.set(questionIndex, newQuestion);

        moduleRepository.save(new Module(module.id(), module.courseId(), module.title(), module.order(),
                module.unlockRule(), module.lessonIds(), updatedQuiz, module.published()));
    }
}
