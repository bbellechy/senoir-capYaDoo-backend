package com.example.senoir_project_capYaDoo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "medication_notifications")
@Getter
@Setter
public class MedicationNotificationEntity {

    @Id
    @GeneratedValue
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "medication_name", nullable = false)
    private String medicationName;

    @Column(name = "notify_time", nullable = false)
    private LocalTime notifyTime;

    @Column(name = "notify_days", nullable = false)
    private String notifyDays;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "is_active")
    private Boolean active = true;
}
