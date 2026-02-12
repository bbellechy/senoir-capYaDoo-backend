package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.constants.IntakePeriod;
import com.example.senoir_project_capYaDoo.constants.IntakeTiming;
import com.example.senoir_project_capYaDoo.constants.RequestStatus;
import org.springframework.security.access.AccessDeniedException;
import com.example.senoir_project_capYaDoo.dto.MedicationBox.MedicationBoxItemRequest;
import com.example.senoir_project_capYaDoo.dto.MedicationBox.MedicationBoxRequest;
import com.example.senoir_project_capYaDoo.dto.MedicationBox.MedicationBoxResponse;
import com.example.senoir_project_capYaDoo.dto.MedicationName.MedicationNameResponse;
import com.example.senoir_project_capYaDoo.entity.MasterMedicationEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationBoxEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationBoxItemEntity;
import com.example.senoir_project_capYaDoo.repository.CareRequestRepository;
import com.example.senoir_project_capYaDoo.repository.MasterMedicationRepository;
import com.example.senoir_project_capYaDoo.repository.MedicationBoxRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

// Explicit import to avoid type resolution issues
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class MedicationBoxService {

    private final MedicationBoxRepository medicationBoxRepository;
    private final MasterMedicationRepository masterMedicationRepository;
    private final CareRequestRepository careRequestRepository;

    /* ================= CREATE ================= */
    @Transactional
    public MedicationBoxResponse create(
            UUID userId,
            MedicationBoxRequest request
    ) {
        MedicationBoxEntity box = new MedicationBoxEntity();
        box.setName(request.getName());
        box.setDescription(request.getDescription());
        box.setCreatedBy(userId);

        // Set schedule from request (box level)
        if (request.getDays() != null && !request.getDays().isEmpty()) {
            box.setDays(request.getDays().toArray(new Integer[0]));
        }
        if (request.getIntakePeriods() != null && !request.getIntakePeriods().isEmpty()) {
            box.setIntakePeriods(request.getIntakePeriods().stream()
                    .map(Enum::name)
                    .collect(Collectors.joining(",")));
        }
        if (request.getIntakeTiming() != null) {
            box.setIntakeTiming(request.getIntakeTiming());
        }

        // Save box first to get ID
        box = medicationBoxRepository.save(box);

        // วิธีใหม่: ส่ง items พร้อม schedule (days/intakePeriods/intakeTiming)
        if (request.getItems() != null && !request.getItems().isEmpty()) {
            for (MedicationBoxItemRequest itemReq : request.getItems()) {
                MedicationBoxItemEntity item = new MedicationBoxItemEntity();
                item.setBox(box);

                // ถ้ามี masterMedicationId → ใช้ master_medication
                if (itemReq.getMasterMedicationId() != null) {
                    MasterMedicationEntity masterMed = masterMedicationRepository.findById(itemReq.getMasterMedicationId())
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "Master medication not found with ID: " + itemReq.getMasterMedicationId() + 
                                    ". Please ensure the medication exists in master_medications table."));
                    item.setMasterMedication(masterMed);
                }
                // ถ้าไม่มี masterMedicationId แต่มี medicationName → ใช้ชื่อที่ user พิมพ์เอง
                else if (itemReq.getMedicationName() != null && !itemReq.getMedicationName().isBlank()) {
                    item.setMedicationName(itemReq.getMedicationName());
                }
                // ถ้าไม่มีทั้งสอง → error
                else {
                    throw new RuntimeException("Either masterMedicationId or medicationName must be provided");
                }


                box.getItems().add(item);
            }
            box = medicationBoxRepository.save(box);
        }
        // วิธีเก่า (backward compatible): ส่งแค่ medicationIds → แปลงเป็น masterMedicationIds
        // แต่ตอนนี้ไม่รองรับแล้ว ต้องส่ง items พร้อม masterMedicationId

        return mapToResponse(box);
    }

    /* ================= GET ALL BY USER ================= */
    public List<MedicationBoxResponse> getAllByUser(UUID userId, UUID requesterId) {
        // ตรวจสอบสิทธิ์: ต้องเป็นเจ้าของหรือ caregiver
        validateAccess(userId, requesterId);
        
        return medicationBoxRepository.findAllByCreatedBy(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    /* ================= GET BY ID ================= */
    public MedicationBoxResponse getById(
            UUID boxId,
            UUID userId,
            UUID requesterId
    ) {
        MedicationBoxEntity box = medicationBoxRepository
                .findById(boxId)
                .orElseThrow(() ->
                        new RuntimeException("Medication box not found"));

        // ตรวจสอบสิทธิ์: ต้องเป็นเจ้าของหรือ caregiver
        validateAccess(box.getCreatedBy(), requesterId);

        return mapToResponse(box);
    }

    /* ================= UPDATE ================= */
    @Transactional
    public MedicationBoxResponse update(
            UUID boxId,
            UUID userId,
            MedicationBoxRequest request
    ) {
        MedicationBoxEntity box = medicationBoxRepository
                .findByIdAndCreatedBy(boxId, userId)
                .orElseThrow(() -> new RuntimeException("No permission or box not found"));

        if (request.getName() != null) {
            box.setName(request.getName());
        }

        if (request.getDescription() != null) {
            box.setDescription(request.getDescription());
        }

        // Update schedule from request (box level)
        if (request.getDays() != null && !request.getDays().isEmpty()) {
            box.setDays(request.getDays().toArray(new Integer[0]));
        }
        if (request.getIntakePeriods() != null && !request.getIntakePeriods().isEmpty()) {
            box.setIntakePeriods(request.getIntakePeriods().stream()
                    .map(Enum::name)
                    .collect(Collectors.joining(",")));
        }
        if (request.getIntakeTiming() != null) {
            box.setIntakeTiming(request.getIntakeTiming());
        }

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            // Clear existing items and replace with new ones
            box.getItems().clear();
            for (MedicationBoxItemRequest itemReq : request.getItems()) {
                MedicationBoxItemEntity item = new MedicationBoxItemEntity();
                item.setBox(box);

                // ถ้ามี masterMedicationId → ใช้ master_medication
                if (itemReq.getMasterMedicationId() != null) {
                    MasterMedicationEntity masterMed = masterMedicationRepository.findById(itemReq.getMasterMedicationId())
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "Master medication not found with ID: " + itemReq.getMasterMedicationId() + 
                                    ". Please ensure the medication exists in master_medications table."));
                    item.setMasterMedication(masterMed);
                }
                // ถ้าไม่มี masterMedicationId แต่มี medicationName → ใช้ชื่อที่ user พิมพ์เอง
                else if (itemReq.getMedicationName() != null && !itemReq.getMedicationName().isBlank()) {
                    item.setMedicationName(itemReq.getMedicationName());
                }
                // ถ้าไม่มีทั้งสอง → error
                else {
                    throw new RuntimeException("Either masterMedicationId or medicationName must be provided");
                }


                box.getItems().add(item);
            }
        }

        return mapToResponse(box);
    }


    /* ================= DELETE ================= */
    @Transactional
    public void delete(
            UUID boxId,
            UUID userId
    ) {
        MedicationBoxEntity box = medicationBoxRepository
                .findByIdAndCreatedBy(boxId, userId)
                .orElseThrow(() ->
                        new RuntimeException("No permission or medication box not found"));

        medicationBoxRepository.delete(box);
    }

    /* ================= ADD MEDICATION ================= */
    @Transactional
    public MedicationBoxResponse addMedication(
            UUID boxId,
            UUID masterMedicationId,
            String medicationName,
            UUID userId
    ) {
        MedicationBoxEntity box = medicationBoxRepository
                .findByIdAndCreatedBy(boxId, userId)
                .orElseThrow(() ->
                        new RuntimeException("No permission or medication box not found"));

        MedicationBoxItemEntity item = new MedicationBoxItemEntity();
        item.setBox(box);

        // ถ้ามี masterMedicationId → ใช้ master_medication
        if (masterMedicationId != null) {
            // Validate master medication exists before proceeding
            MasterMedicationEntity masterMed = masterMedicationRepository.findById(masterMedicationId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Master medication not found with ID: " + masterMedicationId + 
                            ". Please ensure the medication exists in master_medications table."));

            // Check if already exists
            boolean exists = box.getItems().stream()
                    .anyMatch(i -> i.getMasterMedication() != null
                            && i.getMasterMedication().getId().equals(masterMedicationId));
            if (exists) {
                return mapToResponse(box);
            }

            // Set master medication (this should work since we validated it exists)
            item.setMasterMedication(masterMed);
        }
        // ถ้าไม่มี masterMedicationId แต่มี medicationName → ใช้ชื่อที่ user พิมพ์เอง
        else if (medicationName != null && !medicationName.isBlank()) {
            // Check if already exists (by name)
            boolean exists = box.getItems().stream()
                    .anyMatch(i -> i.getMedicationName() != null
                            && i.getMedicationName().equals(medicationName));
            if (exists) {
                return mapToResponse(box);
            }

            item.setMedicationName(medicationName);
        }
        // ถ้าไม่มีทั้งสอง → error
        else {
            throw new RuntimeException("Either masterMedicationId or medicationName must be provided");
        }

        box.getItems().add(item);
        
        // Save the box (which will cascade save the item)
        // This ensures the masterMedication reference is properly persisted
        box = medicationBoxRepository.save(box);
        
        return mapToResponse(box);
    }

    /* ================= REMOVE MEDICATION ================= */
    @Transactional
    public MedicationBoxResponse removeMedication(
            UUID boxId,
            UUID itemId,
            UUID userId
    ) {
        MedicationBoxEntity box = medicationBoxRepository
                .findByIdAndCreatedBy(boxId, userId)
                .orElseThrow(() ->
                        new RuntimeException("No permission or medication box not found"));

        // Remove item from collection
        boolean removed = box.getItems()
                .removeIf(item -> item.getId().equals(itemId));
        
        if (!removed) {
            throw new RuntimeException("Medication item not found in box: " + itemId);
        }

        // Save box to persist the removal (orphanRemoval will delete the item from database)
        box = medicationBoxRepository.save(box);

        return mapToResponse(box);
    }

    /* ================= MAP TO RESPONSE ================= */
    private MedicationBoxResponse mapToResponse(
            MedicationBoxEntity box
    ) {
        // Ensure items are loaded (in case of lazy loading)
        Set<MedicationBoxItemEntity> items = box.getItems();
        if (items == null) {
            items = new HashSet<>();
        }
        
        Set<MedicationNameResponse> medications = items
                .stream()
                .map(item -> {
                    // ถ้ามี masterMedication → ใช้ชื่อจาก master
                    if (item.getMasterMedication() != null) {
                        MasterMedicationEntity masterMed = item.getMasterMedication();
                        String name = masterMed.getTradenameTh() != null && !masterMed.getTradenameTh().isBlank()
                                ? masterMed.getTradenameTh()
                                : masterMed.getTradenameEn();
                        return new MedicationNameResponse(
                                item.getId(), // ใช้ item id (เอาไว้ลบออกจากกล่องด้วย endpoint /medications/{itemId})
                                name != null ? name : "Unknown"
                        );
                    }
                    // ถ้าไม่มี masterMedication → ใช้ชื่อที่ user พิมพ์เอง
                    else if (item.getMedicationName() != null && !item.getMedicationName().isBlank()) {
                        return new MedicationNameResponse(
                                item.getId(), // ใช้ item id แทน
                                item.getMedicationName()
                        );
                    }
                    // ถ้าไม่มีทั้งสอง → skip (ไม่ควรเกิดขึ้น)
                    else {
                        return new MedicationNameResponse(
                                item.getId(),
                                "Unknown"
                        );
                    }
                })
                .collect(Collectors.toSet());

        // Convert days array to list
        List<Integer> daysList = null;
        if (box.getDays() != null && box.getDays().length > 0) {
            daysList = Arrays.asList(box.getDays());
        }

        // Convert intakePeriods CSV to list
        List<IntakePeriod> periodsList = null;
        if (box.getIntakePeriods() != null && !box.getIntakePeriods().isBlank()) {
            periodsList = Arrays.stream(box.getIntakePeriods().split(","))
                    .map(String::trim)
                    .map(IntakePeriod::valueOf)
                    .collect(Collectors.toList());
        }

        return new MedicationBoxResponse(
                box.getId(),
                box.getName(),
                box.getDescription(),
                box.getCreatedAt(),
                daysList,
                periodsList,
                box.getIntakeTiming(),
                medications
        );
    }

    /* ================= VALIDATE ACCESS ================= */
    /**
     * ตรวจสอบสิทธิ์การเข้าถึง:
     * - ถ้า userId == requesterId → อนุญาต (เจ้าของ)
     * - ถ้า userId != requesterId → ตรวจสอบว่า requesterId เป็น caregiver ของ userId หรือไม่
     */
    private void validateAccess(UUID userId, UUID requesterId) {
        // ถ้าเป็นเจ้าของ → อนุญาต
        if (userId.equals(requesterId)) {
            return;
        }

        // ตรวจสอบว่า requesterId เป็น caregiver ของ userId หรือไม่
        boolean isCaregiver = careRequestRepository
                .findByCaregiverIdAndPatientIdAndStatus(
                        requesterId,
                        userId,
                        RequestStatus.ACCEPTED
                )
                .isPresent();

        if (!isCaregiver) {
            throw new AccessDeniedException("No permission: You are not the owner or caregiver of this user");
        }
    }
}