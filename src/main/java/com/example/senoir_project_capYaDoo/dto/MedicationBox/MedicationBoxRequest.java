package com.example.senoir_project_capYaDoo.dto.MedicationBox;

import com.example.senoir_project_capYaDoo.constants.IntakePeriod;
import com.example.senoir_project_capYaDoo.constants.IntakeTiming;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class MedicationBoxRequest {

    private String name;
    private String description;

    // Schedule สำหรับกล่องยา (ใช้กับทุก item ในกล่อง)
    private List<Integer> days;          // 1-7 (Mon-Sun)
    private List<IntakePeriod> intakePeriods;  // MORNING, NOON, EVENING, BEDTIME
    private IntakeTiming intakeTiming;    // BEFORE_MEAL, AFTER_MEAL, etc.

    // ต้องส่ง items พร้อม masterMedicationId (จาก master_medications)
    private List<MedicationBoxItemRequest> items;
}
