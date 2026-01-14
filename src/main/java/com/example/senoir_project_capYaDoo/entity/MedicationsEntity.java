package com.example.senoir_project_capYaDoo.entity;


import com.example.senoir_project_capYaDoo.constants.IntakeTiming;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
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

    @Column(nullable = false)
    private UUID userId;

    @ManyToOne
    @JoinColumn(name = "master_id", nullable = true)
    private MasterMedicationEntity masterMedicationEntity;

}