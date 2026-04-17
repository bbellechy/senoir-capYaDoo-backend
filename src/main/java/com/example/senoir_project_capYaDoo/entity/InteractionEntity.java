package com.example.senoir_project_capYaDoo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "interactions")
@Getter
@Setter
public class InteractionEntity {

    @Id
    @GeneratedValue
    @GenericGenerator(name = "uuid-generator", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "severity")
    private String severity; // e.g., MINOR, MODERATE, SEVERE

    @Column(name = "description", columnDefinition = "text")
    private String description;

    @Column(name = "recommendation", columnDefinition = "text")
    private String recommendation;

    @OneToMany(mappedBy = "interaction", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<InteractionDrugEntity> interactionDrugs = new HashSet<>();
}
