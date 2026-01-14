package com.example.senoir_project_capYaDoo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "symptom_records")
@Getter
@Setter
public class SymptomRecordEntity {


    @Id
    @GeneratedValue
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "record_date", nullable = false)
    private LocalDate recordDate;

    @Column(name = "record_time", nullable = false)
    private LocalTime recordTime;

    @Column(name = "medication_name", nullable = false)
    private String medicationName;

    @Column(name = "severity_level")
    private Integer severityLevel;

    @Column(name = "symptom")
    private String symptom;

    @Column(name = "user_id", nullable = false)
    private UUID userId;
}