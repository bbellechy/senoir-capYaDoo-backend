package com.example.senoir_project_capYaDoo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import java.util.UUID;

@Entity
@Table(name = "interaction_drugs")
@Getter
@Setter
public class InteractionDrugEntity {

    @Id
    @GeneratedValue
    @GenericGenerator(name = "uuid-generator", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "interaction_id", nullable = false)
    private InteractionEntity interaction;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "master_medication_id", nullable = false)
    private MasterMedicationEntity masterMedication;
}
