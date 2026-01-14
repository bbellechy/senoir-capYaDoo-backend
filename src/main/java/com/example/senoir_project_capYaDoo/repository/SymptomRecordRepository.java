package com.example.senoir_project_capYaDoo.repository;

import com.example.senoir_project_capYaDoo.entity.SymptomRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SymptomRecordRepository
        extends JpaRepository<SymptomRecordEntity, UUID> {

    List<SymptomRecordEntity> findByUserId(UUID userId);

    Optional<SymptomRecordEntity> findByIdAndUserId(UUID id, UUID userId);
}