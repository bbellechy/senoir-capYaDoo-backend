package com.example.senoir_project_capYaDoo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;
import java.util.UUID;

@Entity
@Table(
    name = "drug_interactions",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"drug_a_id", "drug_b_id"})
    }
)
@Getter
@Setter
public class DrugInteractionEntity {

    @Id
    @GeneratedValue
    @GenericGenerator(name = "uuid-generator", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drug_a_id", nullable = false)
    private MasterMedicationEntity drugA;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drug_b_id", nullable = false)
    private MasterMedicationEntity drugB;

    @Column(name = "severity")
    private String severity; // e.g., MINOR, MODERATE, SEVERE

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "recommendation", columnDefinition = "text")
    private String recommendation;
}
