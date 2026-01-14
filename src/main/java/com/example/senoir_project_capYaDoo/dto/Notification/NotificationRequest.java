package com.example.senoir_project_capYaDoo.dto.Notification;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
import java.util.UUID;

@Getter
@Setter
public class NotificationRequest {

    @NotBlank
    private String medicationName;

    @NotNull
    private LocalTime notifyTime;

    @NotBlank
    private String notifyDays; // MON,TUE,WED

    @NotNull
    private UUID userId;
}
