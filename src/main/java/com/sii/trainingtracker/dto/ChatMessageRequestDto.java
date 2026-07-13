package com.sii.trainingtracker.dto;

import jakarta.validation.constraints.NotBlank;

public record ChatMessageRequestDto(@NotBlank String text) {
}
