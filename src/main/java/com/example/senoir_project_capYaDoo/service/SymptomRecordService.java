package com.example.senoir_project_capYaDoo.service;


import com.example.senoir_project_capYaDoo.dto.SymptomRecord.SymptomRecordRequest;
import com.example.senoir_project_capYaDoo.dto.SymptomRecord.SymptomRecordResponse;
import com.example.senoir_project_capYaDoo.entity.SymptomRecordEntity;
import com.example.senoir_project_capYaDoo.repository.SymptomRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SymptomRecordService {

    private final SymptomRecordRepository symptomRecordRepository;

    /* CREATE */
    public SymptomRecordResponse create(SymptomRecordRequest req) {
        SymptomRecordEntity e = new SymptomRecordEntity();
        e.setRecordDate(req.getDate());
        e.setRecordTime(req.getTime());
        e.setMedicationName(req.getMedicationName());
        e.setSeverityLevel(req.getSeverityLevel());
        e.setSymptom(req.getSymptom());
        e.setUserId(req.getUserId());

        return toResponse(symptomRecordRepository.save(e));
    }

    /* UPDATE */
    public SymptomRecordResponse update(UUID id, SymptomRecordRequest req) {
        SymptomRecordEntity e = symptomRecordRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Record not found"));

        // Update existing entity instead of creating a new row (preserve id)
        e.setRecordDate(req.getDate());
        e.setRecordTime(req.getTime());
        e.setMedicationName(req.getMedicationName());
        e.setSeverityLevel(req.getSeverityLevel());
        e.setSymptom(req.getSymptom());
        // Preserve original userId to avoid accidental reassignment

        return toResponse(symptomRecordRepository.save(e));
    }

    /* DELETE */
    public void delete(UUID id) {
        symptomRecordRepository.deleteById(id);
    }

    /* GET BY USER */
    public List<SymptomRecordResponse> getSymptoms(
            UUID userId,
            UUID symptomId
    ) {

        if (symptomId == null) {
            // 🔹 ดึงทั้งหมดของ user
            return symptomRecordRepository.findByUserId(userId)
                    .stream()
                    .map(this::toResponse)
                    .toList();
        }

        // 🔹 ดึงรายการเดียว + ต้องเป็นของ user นี้
        SymptomRecordEntity entity = symptomRecordRepository
                .findByIdAndUserId(symptomId, userId)
                .orElseThrow(() -> new RuntimeException("Symptom not found"));

        return List.of(toResponse(entity));
    }

    private SymptomRecordResponse toResponse(SymptomRecordEntity e) {
        return new SymptomRecordResponse(
                e.getId(),
                e.getRecordDate(),
                e.getRecordTime(),
                e.getMedicationName(),
                e.getSeverityLevel(),
                e.getSymptom(),
                e.getUserId()
        );
    }
}
