package com.example.senoir_project_capYaDoo.dto.SymptomRecord;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@Setter
public class SymptomRecordRequest {

    @NotNull(message = "Date is required")
    private LocalDate date;

    @NotNull(message = "Time is required")
    private LocalTime time;

    @NotBlank(message = "Medication name is required")
    private String medicationName;

    private Integer severityLevel;

    private String symptom;

    @NotNull(message = "User id is required")
    private UUID userId;
}