package com.example.senoir_project_capYaDoo.repository;

import com.example.senoir_project_capYaDoo.entity.MedicationBoxItemEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationBoxItemId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MedicationBoxItemRepository
        extends JpaRepository<MedicationBoxItemEntity, MedicationBoxItemId> {

    List<MedicationBoxItemEntity> findByBox_Id(UUID boxId);
}