package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.client.ExtractedTemplateStyle;
import com.sii.trainingtracker.dto.IngestionRunSummaryDto;
import com.sii.trainingtracker.service.IngestionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/ingestion")
public class AdminIngestionController {

    private final IngestionService ingestionService;

    public AdminIngestionController(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping("/run")
    public ResponseEntity<IngestionRunSummaryDto> run(@RequestParam(defaultValue = "false") boolean forceReingest,
                                                        @RequestParam(required = false) List<String> filenames,
                                                        @RequestParam(required = false) String team,
                                                        @RequestParam(required = false) String courseTitle,
                                                        @RequestParam(required = false) String createdBy,
                                                        @RequestParam(required = false) String styleInstruction) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ingestionService.triggerRun(forceReingest, filenames, team, courseTitle, createdBy, styleInstruction));
    }

    @GetMapping("/status")
    public IngestionRunSummaryDto status() {
        return ingestionService.getLastRunStatus();
    }

    @GetMapping("/template-style")
    public ExtractedTemplateStyle extractTemplateStyle(@RequestParam String filename) {
        return ingestionService.extractTemplateStyle(filename);
    }
}
