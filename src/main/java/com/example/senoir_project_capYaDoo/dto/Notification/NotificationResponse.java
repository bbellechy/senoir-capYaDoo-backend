package com.example.senoir_project_capYaDoo.dto.Notification;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class NotificationResponse {

    private UUID id;
    private String medicationName;
    private LocalTime notifyTime;
    private String notifyDays;
    private UUID userId;
    private Boolean active;
}
