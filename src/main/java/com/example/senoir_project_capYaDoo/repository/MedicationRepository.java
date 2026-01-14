package com.example.senoir_project_capYaDoo.repository;


import com.example.senoir_project_capYaDoo.entity.MedicationsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicationRepository extends JpaRepository<MedicationsEntity, UUID> {
    List<MedicationsEntity> findByUserId(UUID userId);

    Optional<MedicationsEntity> findByIdAndUserId(UUID id, UUID userId);

    void deleteById(UUID id);

    List<MedicationsEntity> findByUserIdAndNameContainingIgnoreCase(UUID userId, String name);
}
