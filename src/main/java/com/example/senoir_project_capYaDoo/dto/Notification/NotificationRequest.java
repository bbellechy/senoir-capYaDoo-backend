package com.example.senoir_project_capYaDoo.dto.Notification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public record NotificationRequest(
        String medicationName,
        Integer[] days,
        String[] times,
        Boolean isActive
) {}

