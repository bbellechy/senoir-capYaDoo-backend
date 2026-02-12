package com.example.senoir_project_capYaDoo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
public class MedicationBoxItemId implements Serializable {

    @Column(name = "medication_box_id", nullable = false)
    private UUID medicationBoxId;

    @Column(name = "master_medication_id", nullable = true)
    private UUID masterMedicationId;

    public MedicationBoxItemId(UUID medicationBoxId, UUID masterMedicationId) {
        this.medicationBoxId = medicationBoxId;
        this.masterMedicationId = masterMedicationId;
    }
}