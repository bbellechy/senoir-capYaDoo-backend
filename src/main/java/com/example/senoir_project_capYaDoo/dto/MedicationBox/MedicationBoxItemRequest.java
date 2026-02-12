package com.example.senoir_project_capYaDoo.dto.MedicationBox;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class MedicationBoxItemRequest {
    private UUID masterMedicationId;  // Optional: ID จาก master_medications (ถ้ามี)
    private String medicationName;    // Optional: ชื่อยาที่ user พิมพ์เอง (ถ้าไม่มี masterMedicationId)
}

