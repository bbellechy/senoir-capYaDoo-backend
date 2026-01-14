package com.example.senoir_project_capYaDoo.dto.SymptomRecord;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class SymptomRecordResponse {

    private UUID id;
    private LocalDate date;
    private LocalTime time;
    private String medicationName;
    private Integer severityLevel;
    private String symptom;
    private UUID userId;
}