package com.sii.trainingtracker.client;

import java.util.List;

public record ChatAnswer(String answer, boolean grounded, List<Citation> citations) {
    public record Citation(String sourceFileName, String heading) {
    }
}
