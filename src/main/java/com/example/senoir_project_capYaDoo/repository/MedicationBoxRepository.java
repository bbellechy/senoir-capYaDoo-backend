package com.example.senoir_project_capYaDoo.repository;

import com.example.senoir_project_capYaDoo.entity.MedicationBoxEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicationBoxRepository
        extends JpaRepository<MedicationBoxEntity, UUID> {

    @EntityGraph(attributePaths = {"items", "items.masterMedication"})
    Optional<MedicationBoxEntity> findByIdAndCreatedBy(UUID id, UUID createdBy);

    @EntityGraph(attributePaths = {"items", "items.masterMedication"})
    List<MedicationBoxEntity> findAllByCreatedBy(UUID createdBy);

    @EntityGraph(attributePaths = {"items", "items.masterMedication"})
    @Override
    Optional<MedicationBoxEntity> findById(UUID id);
}
