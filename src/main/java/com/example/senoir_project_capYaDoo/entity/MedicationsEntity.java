package com.example.senoir_project_capYaDoo.entity;


import com.example.senoir_project_capYaDoo.constants.IntakeTiming;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "medications")
@Getter
@Setter
public class MedicationsEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    private String name;
    private BigDecimal dosage;
    private String unit;

    @Column(name = "times_per_day")
    private Integer timesPerDay;

    @Enumerated(EnumType.STRING)
    @Column(name = "intake_timing")
    private IntakeTiming intakeTiming;

    @Column(name = "intake_periods")
    private String intakePeriods;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(columnDefinition = "TEXT")
    private String recommendation;

    @Column(nullable = false)
    private UUID userId;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "integer[]", nullable = false)
    private Integer[] days; // 1=Mon ... 7=Sun

    @Column(nullable = false)
    private Integer remainingQuantity;

    private LocalDate startDate;
    private LocalDate endDate;

    @Column(nullable = false)
    private Boolean isActive = true;

    private LocalDateTime deletedAt;

    private Set<LocalTime> intakeTimes;

    @ManyToOne
    @JoinColumn(name = "master_id", nullable = true)
    private MasterMedicationEntity masterMedicationEntity;

}