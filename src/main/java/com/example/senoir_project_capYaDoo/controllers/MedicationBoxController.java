package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.MedicationBox.MedicationBoxRequest;
import com.example.senoir_project_capYaDoo.dto.MedicationBox.MedicationBoxResponse;
import com.example.senoir_project_capYaDoo.entity.MedicationIntakeEntity;
import com.example.senoir_project_capYaDoo.service.DailyMedicationService;
import com.example.senoir_project_capYaDoo.service.MedicationBoxService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/medication-boxes")
@RequiredArgsConstructor
public class MedicationBoxController {

    private final MedicationBoxService service;
    private final DailyMedicationService dailyMedicationService;

    // 🔐 helper ดึง userId จาก JWT (เหมือน Notification)
    private UUID getUserId(HttpServletRequest request) {
        UUID userId = (UUID) request.getAttribute("userId");
        if (userId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "JWT is missing or invalid"
            );
        }
        return userId;
    }

    // =========================
    // CREATE กล่องยา (ยังไม่ต้องมียา)
    // =========================
    @PostMapping
    public MedicationBoxResponse create(
            HttpServletRequest request,
            @RequestBody MedicationBoxRequest req
    ) {
        UUID userId = getUserId(request);
        return service.create(userId, req);
    }

    // =========================
    // GET กล่องยาของตัวเองทั้งหมด (หรือของ user ที่กำลังดูแล)
    // =========================
    @GetMapping
    public List<MedicationBoxResponse> getMyBoxes(
            HttpServletRequest request,
            @RequestParam(required = false) UUID userId
    ) {
        UUID requesterId = getUserId(request);
        // ถ้าไม่ระบุ userId → ใช้ requesterId (ดูของตัวเอง)
        UUID targetUserId = userId != null ? userId : requesterId;
        return service.getAllByUser(targetUserId, requesterId);
    }


    // =========================
    // GET กล่องยาตาม ID
    // =========================
    @GetMapping("/{id}")
    public MedicationBoxResponse getById(
            HttpServletRequest request,
            @PathVariable UUID id,
            @RequestParam(required = false) UUID userId
    ) {
        UUID requesterId = getUserId(request);
        // ถ้าไม่ระบุ userId → ใช้ requesterId (ดูของตัวเอง)
        UUID targetUserId = userId != null ? userId : requesterId;
        return service.getById(id, targetUserId, requesterId);
    }

    // =========================
    // UPDATE กล่องยา
    // =========================
    @PutMapping("/{id}")
    public MedicationBoxResponse update(
            HttpServletRequest request,
            @PathVariable UUID id,
            @RequestBody MedicationBoxRequest req
    ) {
        UUID userId = getUserId(request);
        return service.update(id, userId, req);
    }

    // =========================
    // DELETE กล่องยา
    // =========================
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            HttpServletRequest request,
            @PathVariable UUID id
    ) {
        UUID userId = getUserId(request);
        service.delete(id, userId);
    }

    // =========================
    // ➕ เพิ่มยาเข้ากล่อง (ทีหลัง)
    // =========================
    @PostMapping("/{boxId}/medications")
    public MedicationBoxResponse addMedication(
            HttpServletRequest request,
            @PathVariable UUID boxId,
            @RequestParam(required = false) UUID masterMedicationId,
            @RequestParam(required = false) String medicationName,
            @RequestParam(required = false) UUID medicationId
    ) {
        UUID userId = getUserId(request);
        return service.addMedication(boxId, masterMedicationId, medicationName, medicationId, userId);
    }

    // =========================
    // ➖ ลบยาออกจากกล่อง
    // =========================
    @DeleteMapping("/{boxId}/medications/{itemId}")
    public MedicationBoxResponse removeMedication(
            HttpServletRequest request,
            @PathVariable UUID boxId,
            @PathVariable UUID itemId
    ) {
        UUID userId = getUserId(request);
        return service.removeMedication(boxId, itemId, userId);
    }

    // =========================
    // GET รายการยาที่ต้องทานในวันนั้น (ของกล่องยา)
    // =========================
    @GetMapping("/{boxId}/daily")
    public List<MedicationIntakeEntity> getDailyForBox(
            HttpServletRequest request,
            @PathVariable UUID boxId,
            @RequestParam java.time.LocalDate date,
            @RequestParam(required = false) UUID userId
    ) {
        UUID requesterId = getUserId(request);
        // ถ้าไม่ระบุ userId → ใช้ requesterId (ดูของตัวเอง)
        UUID targetUserId = userId != null ? userId : requesterId;
        return dailyMedicationService.getDailyForBox(boxId, targetUserId, requesterId, date);
    }

    // =========================
    // POST ยืนยันการทานยาทั้งกล่องในวันนั้น
    // =========================
    @PostMapping("/{boxId}/daily/take")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void takeBox(
            HttpServletRequest request,
            @PathVariable UUID boxId,
            @RequestParam java.time.LocalDate date,
            @RequestParam(required = false) String period
    ) {
        UUID requesterId = getUserId(request);
        dailyMedicationService.markBoxAsTaken(boxId, requesterId, date, period);
    }
}


