package com.example.senoir_project_capYaDoo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "notification_setting")
@Getter
@Setter
public class NotificationSetting {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String medicationName;


    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "integer[]", nullable = false)
    private Integer[] days;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "time[]", nullable = false)
    private LocalTime[] times;

    @Column(nullable = false)
    private Integer baseNotificationId;

    @Column(nullable = false)
    private Boolean isActive = true;
}
