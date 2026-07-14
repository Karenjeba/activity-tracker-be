package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.dto.LessonDetailDto;
import com.sii.trainingtracker.exception.ResourceNotFoundException;
import com.sii.trainingtracker.model.DocumentChunk;
import com.sii.trainingtracker.model.DriveDocumentLink;
import com.sii.trainingtracker.model.Lesson;
import com.sii.trainingtracker.model.SourceDocument;
import com.sii.trainingtracker.repository.DocumentChunkRepository;
import com.sii.trainingtracker.repository.DriveDocumentLinkRepository;
import com.sii.trainingtracker.repository.LessonRepository;
import com.sii.trainingtracker.repository.SourceDocumentRepository;
import com.sii.trainingtracker.service.LessonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LessonServiceImpl implements LessonService {

    private static final Logger log = LoggerFactory.getLogger(LessonServiceImpl.class);

    private final LessonRepository lessonRepository;
    private final DocumentChunkRepository documentChunkRepository;
    private final SourceDocumentRepository sourceDocumentRepository;
    private final DriveDocumentLinkRepository driveDocumentLinkRepository;

    public LessonServiceImpl(
            LessonRepository lessonRepository,
            DocumentChunkRepository documentChunkRepository,
            SourceDocumentRepository sourceDocumentRepository,
            DriveDocumentLinkRepository driveDocumentLinkRepository
    ) {
        this.lessonRepository = lessonRepository;
        this.documentChunkRepository = documentChunkRepository;
        this.sourceDocumentRepository = sourceDocumentRepository;
        this.driveDocumentLinkRepository = driveDocumentLinkRepository;
    }

    @Override
    public LessonDetailDto getLessonDetail(String lessonId) {
        log.debug("Fetching lesson detail: lessonId={}", lessonId);
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson", lessonId));

        String sourceFileName = resolveSourceFileName(lesson);
        String driveViewLink = sourceFileName == null ? null : resolveDriveViewLink(sourceFileName);

        return new LessonDetailDto(
                lesson.id(),
                lesson.moduleId(),
                lesson.title(),
                lesson.summary(),
                lesson.difficulty(),
                lesson.bulletPoints(),
                sourceFileName,
                driveViewLink
        );
    }

    private String resolveSourceFileName(Lesson lesson) {
        if (lesson.sourceChunkIds() == null || lesson.sourceChunkIds().isEmpty()) {
            return null;
        }
        return documentChunkRepository.findById(lesson.sourceChunkIds().get(0))
                .map(DocumentChunk::sourceDocumentId)
                .flatMap(sourceDocumentRepository::findById)
                .map(SourceDocument::fileName)
                .orElse(null);
    }

    private String resolveDriveViewLink(String fileName) {
        return driveDocumentLinkRepository.findById(fileName)
                .map(DriveDocumentLink::webViewLink)
                .orElse(null);
    }
}
