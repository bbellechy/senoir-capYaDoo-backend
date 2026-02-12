package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.dto.AddMedication.MedicationRequest;
import com.example.senoir_project_capYaDoo.entity.MasterMedicationEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationsEntity;
import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.MasterMedicationRepository;
import com.example.senoir_project_capYaDoo.repository.MedicationRepository;
import com.example.senoir_project_capYaDoo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicationService {

    private final MedicationRepository medicationRepository;
    private final MasterMedicationRepository masterMedicationRepository;
    private final UserRepository userRepository;

    public MedicationsEntity createMedication(MedicationRequest request) {
        if (request.getUserId() == null) {
            throw new IllegalArgumentException("userId is required");
        }
        if (request.getDays() == null || request.getDays().isEmpty()) {
            throw new IllegalArgumentException("days is required (1=Mon ... 7=Sun)");
        }
        if (request.getRemainingQuantity() == null) {
            throw new IllegalArgumentException("remainingQuantity is required");
        }
        if (request.getIntakePeriods() == null || request.getIntakePeriods().isEmpty()) {
            throw new IllegalArgumentException("intakePeriods is required (MORNING/NOON/EVENING/BEDTIME)");
        }

        MedicationsEntity medication = new MedicationsEntity();
        medication.setUserId(request.getUserId());
        medication.setName(request.getName());
        medication.setDosage(request.getDosage());
        medication.setUnit(request.getUnit());
        medication.setTimesPerDay(request.getTimesPerDay());
        medication.setIntakeTiming(request.getIntakeTiming());
        medication.setExpiryDate(request.getExpiryDate());
        medication.setRecommendation(request.getRecommendation());
        medication.setNotes(request.getNotes());
        medication.setDays(
                request.getDays().toArray(new Integer[0])
        );

        medication.setRemainingQuantity(
                request.getRemainingQuantity()
        );

        medication.setStartDate(
                request.getStartDate() != null
                        ? request.getStartDate()
                        : LocalDate.now()
        );

        medication.setEndDate(request.getEndDate());
        medication.setIsActive(true);
        medication.setDeletedAt(null);

        // List<Enum> → CSV (เช่น MORNING,EVENING)
        String periods = request.getIntakePeriods()
                .stream()
                .map(Enum::name)
                .collect(Collectors.joining(","));
        medication.setIntakePeriods(periods);

        // master_id (optional)
        if (request.getMasterId() != null) {
            MasterMedicationEntity master = masterMedicationRepository
                    .findById(request.getMasterId())
                    .orElseThrow(() ->
                            new RuntimeException("Master medication not found"));
            medication.setMasterMedicationEntity(master);
        }

        return medicationRepository.save(medication);
    }

    public MedicationsEntity updateMedication(
            UUID medicationId,
            UUID userId,
            MedicationRequest request) {

        MedicationsEntity medication = medicationRepository
                .findByIdAndUserId(medicationId, userId)
                .orElseThrow(() -> new RuntimeException("Medication not found"));

        medication.setName(request.getName());
        medication.setDosage(request.getDosage());
        medication.setUnit(request.getUnit());
        medication.setTimesPerDay(request.getTimesPerDay());
        medication.setIntakeTiming(request.getIntakeTiming());
        medication.setExpiryDate(request.getExpiryDate());
        medication.setRecommendation(request.getRecommendation());
        medication.setNotes(request.getNotes());

        if (request.getDays() != null) {
            medication.setDays(
                    request.getDays().toArray(new Integer[0])
            );
        }

        if (request.getRemainingQuantity() != null) {
            medication.setRemainingQuantity(
                    request.getRemainingQuantity()
            );
        }

        medication.setStartDate(request.getStartDate());
        medication.setEndDate(request.getEndDate());

        String periods = request.getIntakePeriods()
                .stream()
                .map(Enum::name)
                .collect(Collectors.joining(","));
        medication.setIntakePeriods(periods);

        return medicationRepository.save(medication);
    }

//    public void deleteMedication(UUID medicationId) {
//        medicationRepository.deleteById(medicationId);
//    }
    @Transactional
    public void deleteMedication(UUID medicationId) {

        MedicationsEntity medication = medicationRepository
                .findById(medicationId)
                .orElseThrow(() -> new RuntimeException("Medication not found"));

        medication.setIsActive(false);
        medication.setDeletedAt(LocalDateTime.now());
        medication.setEndDate(LocalDate.now()); // วันนี้ยังเห็น

        medicationRepository.save(medication);
    }

    public List<MedicationsEntity> searchMedication(UUID userId, String keyword) {

        List<MedicationsEntity> meds;

        if (keyword == null || keyword.isBlank()) {
            meds = medicationRepository.findByUserIdAndIsActiveTrue(userId);
        } else {
            meds = medicationRepository
                    .findByUserIdAndNameContainingIgnoreCase(userId, keyword)
                    .stream()
                    .filter(MedicationsEntity::getIsActive)
                    .toList();
        }

        return meds;
    }

//    public List<MedicationsEntity> getMedicationsByUser(UUID user) {
//        return medicationRepository.findByUserId(user);
//    }

    public MedicationsEntity getMedicationById(UUID medicationId, UUID userId) {

        return medicationRepository
                .findByIdAndUserId(medicationId, userId)
                .orElseThrow(() ->
                        new RuntimeException("Medication not found"));
    }

}