package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.constants.IntakePeriod;
import com.example.senoir_project_capYaDoo.constants.IntakeStatus;
import com.example.senoir_project_capYaDoo.constants.IntakeTiming;
import com.example.senoir_project_capYaDoo.constants.RequestStatus;
import com.example.senoir_project_capYaDoo.dto.Notification.DailyMedicationResponse;
import com.example.senoir_project_capYaDoo.entity.MasterMedicationEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationBoxEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationBoxItemEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationIntakeEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationsEntity;
import com.example.senoir_project_capYaDoo.entity.NotificationSetting;
import com.example.senoir_project_capYaDoo.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DailyMedicationService {

    private final MedicationRepository medicationRepository;
    private final MedicationIntakeRepository intakeRepository;
    private final MedicationBoxRepository medicationBoxRepository;
    private final MedicationBoxItemRepository medicationBoxItemRepository;
    private final MasterMedicationRepository masterMedicationRepository;
    private final CareRequestRepository careRequestRepository;

    private static final int MEAL_OFFSET_MINUTES = 30;

    // =========================
    // GET ยาที่ต้องกินในวันนั้น
    // =========================
    @Transactional
    public List<MedicationIntakeEntity> getDaily(
            UUID userId,
            LocalDate date
    ) {

        List<MedicationsEntity> medications =
                medicationRepository.findByUserId(userId);

        int today = date.getDayOfWeek().getValue(); // 1–7

        for (MedicationsEntity med : medications) {
            // Skip deleted/inactive medications for new dates (but keep historical records)
            if (!Boolean.TRUE.equals(med.getIsActive())) {
                continue;
            }

            // ❌ ไม่ได้กินวันนี้
            if (!Arrays.asList(med.getDays()).contains(today)) {
                continue;
            }

            Set<LocalTime> intakeTimes = computeIntakeTimes(med);
            for (LocalTime time : intakeTimes) {

                boolean exists =
                        intakeRepository.existsByMedicationAndIntakeDateAndIntakeTime(
                                med, date, time
                        );

                if (!exists) {
                    MedicationIntakeEntity intake = new MedicationIntakeEntity();
                    intake.setMedication(med);
                    intake.setUserId(userId);
                    intake.setIntakeDate(date);
                    intake.setIntakeTime(time);
                    intake.setStatus(IntakeStatus.PENDING);

                    intakeRepository.save(intake);
                }
            }
        }

        return intakeRepository.findByUserIdAndIntakeDate(userId, date);
    }

    /**
     * Get daily intakes for a target user. Requester can be the owner or an accepted caregiver.
     * This is used for caregiver mode to see correct TAKEN/PENDING statuses for the patient.
     */
    @Transactional
    public List<MedicationIntakeEntity> getDailyForUser(
            UUID targetUserId,
            UUID requesterId,
            LocalDate date
    ) {
        validateAccess(targetUserId, requesterId);
        return getDaily(targetUserId, date);
    }

    private Set<LocalTime> computeIntakeTimes(MedicationsEntity med) {
        // New logic: derive times from intakePeriods (MORNING/NOON/EVENING/BEDTIME),
        // because intakeTimes is not persisted in DB.
        String periodsCsv = med.getIntakePeriods();
        if (periodsCsv == null || periodsCsv.isBlank()) {
            return Collections.emptySet();
        }

        Set<LocalTime> baseTimes = new LinkedHashSet<>();
        for (String raw : periodsCsv.split(",")) {
            String token = raw == null ? "" : raw.trim();
            if (token.isEmpty()) continue;

            IntakePeriod p;
            try {
                p = IntakePeriod.valueOf(token);
            } catch (IllegalArgumentException ex) {
                continue; // ignore unknown tokens
            }

            switch (p) {
                case MORNING -> baseTimes.add(LocalTime.of(8, 0));
                case NOON -> baseTimes.add(LocalTime.of(12, 0));
                case EVENING -> baseTimes.add(LocalTime.of(18, 0));
                case BEDTIME -> baseTimes.add(LocalTime.of(21, 0));
            }
        }

        IntakeTiming timing = med.getIntakeTiming();
        if (timing == null || timing == IntakeTiming.WITH_MEAL || timing == IntakeTiming.IMMEDIATE) {
            return baseTimes;
        }

        int deltaMinutes = switch (timing) {
            case BEFORE_MEAL -> -MEAL_OFFSET_MINUTES;
            case AFTER_MEAL -> MEAL_OFFSET_MINUTES;
            default -> 0;
        };

        if (deltaMinutes == 0) {
            return baseTimes;
        }

        Set<LocalTime> adjusted = new LinkedHashSet<>();
        for (LocalTime t : baseTimes) {
            LocalTime shifted = t.plusMinutes(deltaMinutes);
            // avoid wrap-around surprises; clamp into same-day range
            if (deltaMinutes < 0 && shifted.isAfter(t)) {
                shifted = LocalTime.MIDNIGHT;
            } else if (deltaMinutes > 0 && shifted.isBefore(t)) {
                shifted = LocalTime.of(23, 59);
            }
            adjusted.add(shifted);
        }
        return adjusted;
    }

    // =========================
    // POST กด "ทานยาแล้ว"
    // =========================
    @Transactional
    public void markAsTaken(UUID intakeId, UUID requesterId) {

        // Try to find intake with medication eagerly loaded first
        MedicationIntakeEntity intake = intakeRepository.findWithMedicationById(intakeId)
                .orElse(null);

        // If not found, try regular findById as fallback
        if (intake == null) {
            intake = intakeRepository.findById(intakeId)
                    .orElseThrow(() -> new NoSuchElementException("Intake not found: " + intakeId));
        }

        UUID intakeOwnerId = intake.getUserId();

        // ตรวจสอบสิทธิ์: ต้องเป็นเจ้าของเท่านั้น (caregiver ดูได้แต่ยืนยันไม่ได้)
        if (intakeOwnerId == null || !intakeOwnerId.equals(requesterId)) {
            throw new AccessDeniedException(
                    String.format("Only the owner can mark medication as taken. Intake owner: %s, Requester: %s",
                            intakeOwnerId, requesterId)
            );
        }

        // อนุญาตให้ยืนยันได้ทั้งวันนี้และวันก่อนหน้า (สำหรับกรณี "ทานล่าช้า" ย้อนวัน)
        if (intake.getIntakeDate() != null && intake.getIntakeDate().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot confirm medication intake for a future date"
            );
        }

        if (intake.getStatus() == IntakeStatus.TAKEN || intake.getStatus() == IntakeStatus.TAKEN_LATE) {
            return;
        }

        // Determine if it's late
        boolean isLate = false;
        if (intake.getStatus() == IntakeStatus.OVERDUE) {
            isLate = true;
        } else {
            LocalDate today = LocalDate.now();
            LocalTime now = LocalTime.now();
            if (intake.getIntakeDate().isBefore(today)) {
                isLate = true;
            } else if (intake.getIntakeDate().isEqual(today) && now.isAfter(intake.getIntakeTime())) {
                isLate = true;
            }
        }

        intake.setStatus(isLate ? IntakeStatus.TAKEN_LATE : IntakeStatus.TAKEN);
        intake.setTakenAt(LocalDateTime.now());

        MedicationsEntity med = intake.getMedication();
        // If medication reference is missing (data integrity issue), still allow marking as taken.
        // This avoids 500 NPE from the frontend action.
        if (med == null) {
            return;
        }

        Integer remaining = med.getRemainingQuantity();
        if (remaining == null) {
            remaining = 0;
        }
        med.setRemainingQuantity(Math.max(0, remaining - 1));
    }

    // =========================
    // GET ยาในกล่องที่ต้องกินในวันนั้น (ใช้ schedule ของกล่อง)
    // =========================
    @Transactional
    public List<MedicationIntakeEntity> getDailyForBox(
            UUID boxId,
            UUID userId,
            UUID requesterId,
            LocalDate date
    ) {
        // Fetch box with items eagerly loaded
        MedicationBoxEntity box = medicationBoxRepository
                .findById(boxId)
                .orElseThrow(() -> new NoSuchElementException("Medication box not found"));

        // ตรวจสอบสิทธิ์: ต้องเป็นเจ้าของหรือ caregiver
        validateAccess(box.getCreatedBy(), requesterId);

        // Ensure items are loaded (in case of lazy loading)
        List<MedicationBoxItemEntity> items = medicationBoxItemRepository.findByBox_Id(boxId);

        // Also try to load from box.getItems() if available
        if (items.isEmpty() && box.getItems() != null && !box.getItems().isEmpty()) {
            items = new java.util.ArrayList<>(box.getItems());
        }
        if (items.isEmpty()) {
            // No items in box - return empty list
            return Collections.emptyList();
        }

        // ใช้ userId จาก box.getCreatedBy() แทน (เพื่อให้ถูกต้อง)
        UUID boxOwnerId = box.getCreatedBy();

        int today = date.getDayOfWeek().getValue(); // 1–7 (1=Mon, 7=Sun)

        // Collect medication IDs in this box first to use for boxAlreadyTaken logic
        final Set<UUID> boxMedicationIds = new java.util.HashSet<>();
        for (MedicationBoxItemEntity item : items) {
            if (item.getMasterMedication() != null) {
                boxMedicationIds.add(item.getMasterMedication().getId());
            } else if (item.getMedicationName() != null && !item.getMedicationName().isBlank()) {
                // For custom medications, we'll try to find a match in the user's medications
                medicationRepository.findByUserId(boxOwnerId).stream()
                        .filter(m -> m.getName().equalsIgnoreCase(item.getMedicationName())
                                && m.getMasterMedicationEntity() == null)
                        .findFirst()
                        .ifPresent(m -> boxMedicationIds.add(m.getId()));
            }
        }

        Set<UUID> medicationIds = new java.util.HashSet<>();

        for (MedicationBoxItemEntity item : items) {
            MedicationsEntity med;

            // ถ้ามี masterMedication → หาหรือสร้าง medications record จาก master_medication
            if (item.getMasterMedication() != null) {
                MasterMedicationEntity masterMed = item.getMasterMedication();
                med = medicationRepository.findByUserIdAndMasterMedicationEntity_Id(boxOwnerId, masterMed.getId())
                        .map(existingMed -> {
                            // ให้ยายังแสดงในรายการยาปกติ: ตั้ง isActive = true (คืนค่าเดิมถ้าถูกปิดไปจากรอบก่อน)
                            if (!Boolean.TRUE.equals(existingMed.getIsActive())) {
                                existingMed.setIsActive(true);
                                medicationRepository.save(existingMed);
                            }
                            return existingMed;
                        })
                        .orElseGet(() -> {
                            // Create new medications record from master_medication
                            // Set isActive = false to prevent it from showing in regular medication list
                            // This medication is only used for box intake tracking
                            MedicationsEntity newMed = new MedicationsEntity();
                            newMed.setUserId(boxOwnerId);
                            newMed.setName(masterMed.getTradenameTh() != null && !masterMed.getTradenameTh().isBlank()
                                    ? masterMed.getTradenameTh()
                                    : masterMed.getTradenameEn());
                            newMed.setMasterMedicationEntity(masterMed);
                            newMed.setDays(new Integer[]{1, 2, 3, 4, 5, 6, 7}); // Default: ทุกวัน
                            newMed.setRemainingQuantity(0); // Default: ไม่มีสต็อก
                            newMed.setIsActive(false); // Set to false - only for box intake tracking, not regular medication list
                            // Set required fields with default values
                            newMed.setDosage(java.math.BigDecimal.ONE); // Default: 1
                            newMed.setUnit("เม็ด"); // Default: เม็ด
                            newMed.setTimesPerDay(1); // Default: 1 ครั้งต่อวัน
                            newMed.setIntakeTiming(IntakeTiming.IMMEDIATE); // Default: IMMEDIATE
                            // Set intake_periods from box or default to MORNING
                            String boxPeriods = box.getIntakePeriods();
                            newMed.setIntakePeriods(boxPeriods != null && !boxPeriods.isBlank()
                                    ? boxPeriods : "MORNING");
                            return medicationRepository.save(newMed);
                        });
            }
            // ถ้าไม่มี masterMedication แต่มี medicationName → สร้าง medications record จากชื่อที่ user พิมพ์เอง
            else if (item.getMedicationName() != null && !item.getMedicationName().isBlank()) {
                // หา medications ที่มีชื่อตรงกันและไม่มี masterMedication (custom medication)
                med = medicationRepository.findByUserId(boxOwnerId).stream()
                        .filter(m -> m.getName().equals(item.getMedicationName())
                                && m.getMasterMedicationEntity() == null)
                        .findFirst()
                        .map(existingMed -> {
                            // ให้ยายังแสดงในรายการยาปกติ: ตั้ง isActive = true (คืนค่าเดิมถ้าถูกปิดไปจากรอบก่อน)
                            if (!Boolean.TRUE.equals(existingMed.getIsActive())) {
                                existingMed.setIsActive(true);
                                medicationRepository.save(existingMed);
                            }
                            return existingMed;
                        })
                        .orElseGet(() -> {
                            // Create new medications record from custom name
                            // Set isActive = false to prevent it from showing in regular medication list
                            // This medication is only used for box intake tracking
                            MedicationsEntity newMed = new MedicationsEntity();
                            newMed.setUserId(boxOwnerId);
                            newMed.setName(item.getMedicationName());
                            newMed.setMasterMedicationEntity(null); // ไม่มี master
                            newMed.setDays(new Integer[]{1, 2, 3, 4, 5, 6, 7}); // Default: ทุกวัน
                            newMed.setRemainingQuantity(0); // Default: ไม่มีสต็อก
                            newMed.setIsActive(false); // Set to false - only for box intake tracking, not regular medication list
                            // Set required fields with default values
                            newMed.setDosage(java.math.BigDecimal.ONE); // Default: 1
                            newMed.setUnit("เม็ด"); // Default: เม็ด
                            newMed.setTimesPerDay(1); // Default: 1 ครั้งต่อวัน
                            newMed.setIntakeTiming(IntakeTiming.IMMEDIATE); // Default: IMMEDIATE
                            // Set intake_periods from box or default to MORNING
                            String boxPeriods = box.getIntakePeriods();
                            newMed.setIntakePeriods(boxPeriods != null && !boxPeriods.isBlank()
                                    ? boxPeriods : "MORNING");
                            return medicationRepository.save(newMed);
                        });
            }
            // ถ้าไม่มีทั้งสอง → skip
            else {
                continue;
            }

            // Add medication ID to the set for filtering later
            medicationIds.add(med.getId());

            // Use box's schedule (days/intakePeriods/intakeTiming) - box level, not item level
            Integer[] boxDays = box.getDays();
            if (boxDays == null || boxDays.length == 0) {
                // Fallback to medication's days if box doesn't have schedule
                boxDays = med.getDays();
                // If still null, default to all days
                if (boxDays == null || boxDays.length == 0) {
                    boxDays = new Integer[]{1, 2, 3, 4, 5, 6, 7};
                }
            }

            if (!Arrays.asList(boxDays).contains(today)) {
                continue;
            }

            // Use box's intakePeriods/intakeTiming (box level, not item level)
            String periodsCsv = box.getIntakePeriods();
            if (periodsCsv == null || periodsCsv.isBlank()) {
                periodsCsv = med.getIntakePeriods();
                // If still null/blank, default to MORNING
                if (periodsCsv == null || periodsCsv.isBlank()) {
                    periodsCsv = "MORNING";
                }
            }

            IntakeTiming timing = box.getIntakeTiming();
            if (timing == null) {
                timing = med.getIntakeTiming();
                // If still null, default to IMMEDIATE
                if (timing == null) {
                    timing = IntakeTiming.IMMEDIATE;
                }
            }

            // Compute times using box item's schedule
            Set<LocalTime> intakeTimes = computeIntakeTimesFromSchedule(periodsCsv, timing);

            // If still empty after computing, skip this item
            if (intakeTimes.isEmpty()) {
                continue;
            }

            for (LocalTime time : intakeTimes) {
                boolean exists =
                        intakeRepository.existsByMedicationAndIntakeDateAndIntakeTime(
                                med, date, time
                        );

                if (!exists) {
                    // ตรวจสอบว่ากล่องนี้ถูกทานไปแล้วหรือยังในวันนี้
                    // โดยตรวจสอบว่ามี intake ใดๆ ในกล่องนี้ที่ status = TAKEN ในวันนี้หรือไม่
                    // แต่ไม่รวมยาที่กำลังสร้าง intake ใหม่ (med.getId()) เพื่อป้องกันการตรวจสอบผิดพลาด
                    boolean boxAlreadyTaken = false;
                    if (!boxMedicationIds.isEmpty()) {
                        // ตรวจสอบเฉพาะ intake ของยาอื่นๆ ในกล่อง (ไม่รวมยาที่กำลังสร้าง intake ใหม่)
                        Set<UUID> otherMedicationIds = new java.util.HashSet<>(boxMedicationIds);
                        // Try to find the medication ID for the current med (either master ID or its own ID)
                        if (med.getMasterMedicationEntity() != null) {
                            otherMedicationIds.remove(med.getMasterMedicationEntity().getId());
                        }
                        otherMedicationIds.remove(med.getId());

                        if (!otherMedicationIds.isEmpty()) {
                            List<MedicationIntakeEntity> existingIntakes = intakeRepository
                                    .findByUserIdAndIntakeDate(boxOwnerId, date)
                                    .stream()
                                    .filter(intake -> intake.getMedicationId() != null
                                            && otherMedicationIds.contains(intake.getMedicationId())
                                            && intake.getStatus() == IntakeStatus.TAKEN)
                                    .toList();
                            boxAlreadyTaken = !existingIntakes.isEmpty();
                        }
                    }

                    MedicationIntakeEntity intake = new MedicationIntakeEntity();
                    intake.setMedication(med);
                    intake.setUserId(boxOwnerId);
                    intake.setIntakeDate(date);
                    intake.setIntakeTime(time);
                    // ถ้ากล่องถูกทานไปแล้ว ให้สร้าง intake ใหม่ด้วย status = TAKEN
                    intake.setStatus(boxAlreadyTaken ? IntakeStatus.TAKEN : IntakeStatus.PENDING);
                    if (boxAlreadyTaken) {
                        intake.setTakenAt(LocalDateTime.now());
                    }

                    MedicationIntakeEntity saved = intakeRepository.save(intake);
                    // Ensure ID is persisted
                    if (saved.getId() == null) {
                        throw new IllegalStateException("Failed to generate intake ID");
                    }
                }
            }
        }

        // Return all intakes for medications in this box for the given date
        // Use medicationIds collected during the loop above
        if (medicationIds.isEmpty()) {
            return Collections.emptyList();
        }

        return intakeRepository.findByUserIdAndIntakeDate(boxOwnerId, date)
                .stream()
                .filter(intake -> intake.getMedicationId() != null
                        && medicationIds.contains(intake.getMedicationId()))
                .toList();
    }

    // =========================
    // POST ยืนยันการทานยาทั้งกล่องในวันนั้น
    // =========================
    @Transactional
    public void markBoxAsTaken(UUID boxId, UUID requesterId, LocalDate date, String periodRaw) {
        // อนุญาตให้ยืนยันได้ทั้งวันนี้และวันก่อนหน้า (สำหรับกรณี "ทานล่าช้า" ย้อนวัน)
        if (date != null && date.isAfter(LocalDate.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cannot confirm medication intake for a future date"
            );
        }

        // Fetch box with items eagerly loaded
        MedicationBoxEntity box = medicationBoxRepository
                .findById(boxId)
                .orElseThrow(() -> new NoSuchElementException("Medication box not found"));

        // ตรวจสอบสิทธิ์: ต้องเป็นเจ้าของเท่านั้น (caregiver ดูได้แต่ยืนยันไม่ได้)
        UUID boxOwnerId = box.getCreatedBy();
        if (boxOwnerId == null || !boxOwnerId.equals(requesterId)) {
            throw new AccessDeniedException(
                    String.format("Only the owner can mark medication as taken. Box owner: %s, Requester: %s",
                            boxOwnerId, requesterId)
            );
        }

        // Get all intake records for this box on the given date
        // This will create intake records if they don't exist
        List<MedicationIntakeEntity> intakes = getDailyForBox(boxId, boxOwnerId, requesterId, date);

        // If period is provided, only mark that period (MORNING/NOON/EVENING/BEDTIME)
        IntakePeriod period = null;
        if (periodRaw != null && !periodRaw.isBlank()) {
            try {
                period = IntakePeriod.valueOf(periodRaw.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException ignored) {
                period = null; // unknown -> fallback to mark all
            }
        }

        // Mark intakes as taken (all or filtered by period)
        for (MedicationIntakeEntity intake : intakes) {
            if (period != null) {
                LocalTime t = intake.getIntakeTime();
                if (t == null) continue;
                int hour = t.getHour();
                boolean inPeriod = switch (period) {
                    case MORNING -> hour >= 5 && hour < 11;
                    case NOON -> hour >= 11 && hour < 16;
                    case EVENING -> hour >= 16 && hour < 21;
                    case BEDTIME -> hour >= 21 || hour < 5;
                };
                if (!inPeriod) continue;
            }
            if (intake.getStatus() != IntakeStatus.TAKEN && intake.getStatus() != IntakeStatus.TAKEN_LATE) {
                // Determine if it's late
                boolean isLate = false;
                if (intake.getStatus() == IntakeStatus.OVERDUE) {
                    isLate = true;
                } else {
                    LocalDate today = LocalDate.now();
                    LocalTime now = LocalTime.now();
                    if (intake.getIntakeDate().isBefore(today)) {
                        isLate = true;
                    } else if (intake.getIntakeDate().isEqual(today) && now.isAfter(intake.getIntakeTime())) {
                        isLate = true;
                    }
                }

                intake.setStatus(isLate ? IntakeStatus.TAKEN_LATE : IntakeStatus.TAKEN);
                intake.setTakenAt(LocalDateTime.now());

                // Eagerly load medication if not already loaded
                MedicationsEntity med = intake.getMedication();
                if (med == null && intake.getMedicationId() != null) {
                    med = medicationRepository.findById(intake.getMedicationId()).orElse(null);
                }

                // If medication reference is missing, skip quantity update
                if (med != null) {
                    Integer remaining = med.getRemainingQuantity();
                    if (remaining == null) {
                        remaining = 0;
                    }
                    med.setRemainingQuantity(Math.max(0, remaining - 1));
                }
            }
        }
    }

    @Transactional
    public void markAsOverdue(UUID intakeId, UUID requesterId) {

        MedicationIntakeEntity intake = intakeRepository.findById(intakeId)
                .orElseThrow(() -> new NoSuchElementException("Intake not found"));

        // security check
        if (!intake.getUserId().equals(requesterId)) {
            throw new AccessDeniedException("Not owner");
        }

        // กัน future / already taken
        if (intake.getStatus() == IntakeStatus.TAKEN || intake.getStatus() == IntakeStatus.TAKEN_LATE) {
            return;
        }

        if (intake.getStatus() == IntakeStatus.OVERDUE) {
            return;
        }

        intake.setStatus(IntakeStatus.OVERDUE);
    }
    
    private Set<LocalTime> computeIntakeTimesFromSchedule(String periodsCsv, IntakeTiming timing) {
        if (periodsCsv == null || periodsCsv.isBlank()) {
            return Collections.emptySet();
        }

        Set<LocalTime> baseTimes = new LinkedHashSet<>();
        for (String raw : periodsCsv.split(",")) {
            String token = raw == null ? "" : raw.trim();
            if (token.isEmpty()) continue;

            IntakePeriod p;
            try {
                p = IntakePeriod.valueOf(token);
            } catch (IllegalArgumentException ex) {
                continue;
            }

            switch (p) {
                case MORNING -> baseTimes.add(LocalTime.of(8, 0));
                case NOON -> baseTimes.add(LocalTime.of(12, 0));
                case EVENING -> baseTimes.add(LocalTime.of(18, 0));
                case BEDTIME -> baseTimes.add(LocalTime.of(21, 0));
            }
        }

        if (timing == null || timing == IntakeTiming.WITH_MEAL || timing == IntakeTiming.IMMEDIATE) {
            return baseTimes;
        }

        int deltaMinutes = switch (timing) {
            case BEFORE_MEAL -> -MEAL_OFFSET_MINUTES;
            case AFTER_MEAL -> MEAL_OFFSET_MINUTES;
            default -> 0;
        };

        if (deltaMinutes == 0) {
            return baseTimes;
        }

        Set<LocalTime> adjusted = new LinkedHashSet<>();
        for (LocalTime t : baseTimes) {
            LocalTime shifted = t.plusMinutes(deltaMinutes);
            if (deltaMinutes < 0 && shifted.isAfter(t)) {
                shifted = LocalTime.MIDNIGHT;
            } else if (deltaMinutes > 0 && shifted.isBefore(t)) {
                shifted = LocalTime.of(23, 59);
            }
            adjusted.add(shifted);
        }
        return adjusted;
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