package com.example.senoir_project_capYaDoo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "medication_box_items")
@Getter
@Setter
@NoArgsConstructor
public class MedicationBoxItemEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "medication_box_id", nullable = false)
    private MedicationBoxEntity box;

    // Optional: ผูกกับ master_medication (ถ้ามี)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "master_medication_id", nullable = true)
    private MasterMedicationEntity masterMedication;

    // สำหรับกรณีที่ user พิมพ์ชื่อยาเอง (ไม่มี masterMedicationId)
    @Column(name = "medication_name")
    private String medicationName;
}