package com.sii.trainingtracker.service;

import com.sii.trainingtracker.dto.IngestionRunSummaryDto;

import java.util.List;

public interface IngestionService {

    IngestionRunSummaryDto triggerRun(boolean forceReingest, List<String> filenames, String team, String courseTitle);

    IngestionRunSummaryDto getLastRunStatus();
}
