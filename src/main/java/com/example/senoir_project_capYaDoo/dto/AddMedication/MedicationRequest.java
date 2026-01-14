package com.example.senoir_project_capYaDoo.dto.AddMedication;

import com.example.senoir_project_capYaDoo.constants.IntakePeriod;
import com.example.senoir_project_capYaDoo.constants.IntakeTiming;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class MedicationRequest {

    private String name;
    private BigDecimal dosage;
    private String unit;
    private Integer timesPerDay;

    private IntakeTiming intakeTiming;
    private List<IntakePeriod> intakePeriods;

    private LocalDate expiryDate;
    private UUID userId;
    private UUID masterId;
}
