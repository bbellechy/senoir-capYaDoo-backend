package com.example.senoir_project_capYaDoo.entity;

import com.example.senoir_project_capYaDoo.constants.IntakeStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(
        name = "medication_intake",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"medication_id", "intake_date", "intake_time"}
                )
        }
)
@Getter @Setter
public class MedicationIntakeEntity {

    @Id
    private UUID id = UUID.randomUUID();

    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medication_id", nullable = false)
    private MedicationsEntity medication;

    // debug/diagnostic: allows us to see what medication_id is on the row even if relation is null
    @Column(name = "medication_id", insertable = false, updatable = false)
    private UUID medicationId;

    private LocalDate intakeDate;
    private LocalTime intakeTime;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false)
    private IntakeStatus status = IntakeStatus.PENDING;

    private LocalDateTime takenAt;
}

