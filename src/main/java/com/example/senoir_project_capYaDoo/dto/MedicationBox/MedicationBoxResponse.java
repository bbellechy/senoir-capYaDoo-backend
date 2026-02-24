package com.example.senoir_project_capYaDoo.dto.MedicationBox;

import com.example.senoir_project_capYaDoo.constants.IntakePeriod;
import com.example.senoir_project_capYaDoo.constants.IntakeTiming;
import com.example.senoir_project_capYaDoo.dto.MedicationName.MedicationNameResponse;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MedicationBoxResponse {

    private UUID id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private List<Integer> days;          // 1-7 (Mon-Sun)
    private List<IntakePeriod> intakePeriods;  // MORNING, NOON, EVENING, BEDTIME
    private IntakeTiming intakeTiming;    // BEFORE_MEAL, AFTER_MEAL, etc.
    /**
     * Ordered list for stable UI rendering (sorted by name).
     * (Using Set here caused unstable ordering and didn't actually de-dup because MedicationNameResponse had no equals/hashCode.)
     */
    private List<MedicationNameResponse> medications;
}
