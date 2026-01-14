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

        MedicationsEntity medication = new MedicationsEntity();
        medication.setUserId(request.getUserId());
        medication.setName(request.getName());
        medication.setDosage(request.getDosage());
        medication.setUnit(request.getUnit());
        medication.setTimesPerDay(request.getTimesPerDay());
        medication.setIntakeTiming(request.getIntakeTiming());
        medication.setExpiryDate(request.getExpiryDate());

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

        String periods = request.getIntakePeriods()
                .stream()
                .map(Enum::name)
                .collect(Collectors.joining(","));
        medication.setIntakePeriods(periods);

        return medicationRepository.save(medication);
    }

    public void deleteMedication(UUID medicationId) {
        medicationRepository.deleteById(medicationId);
    }

    public List<MedicationsEntity> searchMedication(UUID userId, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return medicationRepository.findByUserId(userId);
        }
        return medicationRepository
                .findByUserIdAndNameContainingIgnoreCase(userId, keyword);
    }

//    public List<MedicationsEntity> getMedicationsByUser(UUID user) {
//        return medicationRepository.findByUserId(user);
//    }

}