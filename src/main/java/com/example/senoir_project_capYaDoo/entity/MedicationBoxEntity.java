package com.example.senoir_project_capYaDoo.entity;

import com.example.senoir_project_capYaDoo.constants.IntakeTiming;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "medication_boxes")
@Getter
@Setter
@NoArgsConstructor
public class MedicationBoxEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Schedule (like medications): 1=Mon ... 7=Sun
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "integer[]")
    private Integer[] days;

    // CSV of IntakePeriod enums: MORNING,NOON,EVENING,BEDTIME
    @Column(name = "intake_periods")
    private String intakePeriods;

    @Enumerated(EnumType.STRING)
    @Column(name = "intake_timing")
    private IntakeTiming intakeTiming;

    @OneToMany(
            mappedBy = "box",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private Set<MedicationBoxItemEntity> items = new HashSet<>();
}
