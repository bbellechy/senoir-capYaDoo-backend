package com.example.senoir_project_capYaDoo.dto.Notification;

import com.example.senoir_project_capYaDoo.constants.IntakeStatus;

import java.time.LocalTime;
import java.util.UUID;

public record DailyMedicationResponse(
        UUID intakeId,
        String medicationName,
        LocalTime time,
        IntakeStatus status
) {}

