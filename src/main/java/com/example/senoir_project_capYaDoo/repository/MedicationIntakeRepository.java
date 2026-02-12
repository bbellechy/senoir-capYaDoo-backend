package com.example.senoir_project_capYaDoo.repository;

import com.example.senoir_project_capYaDoo.entity.MedicationIntakeEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationsEntity;
import com.example.senoir_project_capYaDoo.entity.NotificationSetting;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MedicationIntakeRepository
        extends JpaRepository<MedicationIntakeEntity, UUID> {

    @EntityGraph(attributePaths = {"medication"})
    Optional<MedicationIntakeEntity> findWithMedicationById(UUID id);

    List<MedicationIntakeEntity> findByUserIdAndIntakeDate(
            UUID userId, LocalDate intakeDate
    );

    // กันข้อมูลซ้ำ
    boolean existsByMedicationAndIntakeDateAndIntakeTime(
            MedicationsEntity medication,
            LocalDate intakeDate,
            LocalTime intakeTime
    );

    // ใช้ตอนดูช่วงเวลา (startDate / endDate)
    List<MedicationIntakeEntity> findByMedication_UserIdAndIntakeDateBetween(
            UUID userId,
            LocalDate startDate,
            LocalDate endDate
    );
}