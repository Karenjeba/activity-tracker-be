package com.sii.trainingtracker.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "employees")
public record Employee(
        @Id String id,
        @NotBlank String name,
        @NotBlank @Email String email,
        @NotBlank String role,
        String team,
        String systemRole   // "EMPLOYEE" | "TECH_LEAD" — null treated as EMPLOYEE
) {
}