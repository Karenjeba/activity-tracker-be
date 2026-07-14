package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.client.ExtractedTemplateStyle;
import com.sii.trainingtracker.client.IngestionJobHandle;
import com.sii.trainingtracker.client.IngestionJobStatus;
import com.sii.trainingtracker.client.PythonAiServiceClient;
import com.sii.trainingtracker.dto.IngestionRunSummaryDto;
import com.sii.trainingtracker.exception.BadRequestException;
import com.sii.trainingtracker.model.IngestionRun;
import com.sii.trainingtracker.repository.IngestionRunRepository;
import com.sii.trainingtracker.service.IngestionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IngestionServiceImpl implements IngestionService {

    private static final Logger log = LoggerFactory.getLogger(IngestionServiceImpl.class);
    private static final String SINGLETON_RUN_ID = "latest";

    private final IngestionRunRepository ingestionRunRepository;
    private final PythonAiServiceClient pythonAiServiceClient;

    public IngestionServiceImpl(IngestionRunRepository ingestionRunRepository,
                                 PythonAiServiceClient pythonAiServiceClient) {
        this.ingestionRunRepository = ingestionRunRepository;
        this.pythonAiServiceClient = pythonAiServiceClient;
    }

    @Override
    public IngestionRunSummaryDto triggerRun(boolean forceReingest, List<String> filenames, String team,
                                              String courseTitle, String createdBy, String styleInstruction) {
        boolean teamGiven = team != null && !team.isBlank();
        boolean titleGiven = courseTitle != null && !courseTitle.isBlank();
        if (teamGiven != titleGiven) {
            throw new BadRequestException("team and courseTitle must be provided together");
        }

        log.info("Triggering ingestion run: forceReingest={}, filenames={}, team={}, courseTitle={}, createdBy={}",
                forceReingest, filenames, team, courseTitle, createdBy);
        IngestionJobHandle handle = pythonAiServiceClient.triggerIngestion(forceReingest, filenames, team, courseTitle,
                createdBy, styleInstruction);
        ingestionRunRepository.save(new IngestionRun(SINGLETON_RUN_ID, handle.jobId()));
        return toSummary(pythonAiServiceClient.getIngestionStatus(handle.jobId()));
    }

    @Override
    public IngestionRunSummaryDto getLastRunStatus() {
        IngestionRun run = ingestionRunRepository.findById(SINGLETON_RUN_ID)
                .orElseThrow(() -> new BadRequestException("No ingestion run has been triggered yet"));
        return toSummary(pythonAiServiceClient.getIngestionStatus(run.lastJobId()));
    }

    @Override
    public ExtractedTemplateStyle extractTemplateStyle(String filename) {
        return pythonAiServiceClient.extractTemplateStyle(filename);
    }

    private IngestionRunSummaryDto toSummary(IngestionJobStatus status) {
        List<String> failures = status.failures() == null
                ? List.of()
                : status.failures().stream().map(f -> f.file() + ": " + f.error()).toList();

        return new IngestionRunSummaryDto(
                status.jobId(),
                status.status(),
                status.filesScanned(),
                status.filesSkipped(),
                status.chunksCreated(),
                status.lessonsGenerated(),
                status.modulesGenerated(),
                failures,
                status.startedAt(),
                status.finishedAt()
        );
    }
}
