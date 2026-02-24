package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.constants.IntakePeriod;
import com.example.senoir_project_capYaDoo.constants.IntakeStatus;
import com.example.senoir_project_capYaDoo.constants.IntakeTiming;
import com.example.senoir_project_capYaDoo.constants.RequestStatus;
import com.example.senoir_project_capYaDoo.entity.MedicationIntakeEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationsEntity;
import com.example.senoir_project_capYaDoo.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DailyMedicationServiceTest {

    @Mock
    private MedicationRepository medicationRepository;

    @Mock
    private MedicationIntakeRepository intakeRepository;

    @Mock
    private MedicationBoxRepository medicationBoxRepository;

    @Mock
    private MedicationBoxItemRepository medicationBoxItemRepository;

    @Mock
    private MasterMedicationRepository masterMedicationRepository;

    @Mock
    private CareRequestRepository careRequestRepository;

    @InjectMocks
    private DailyMedicationService dailyMedicationService;

    private UUID userId;
    private UUID medicationId;
    private UUID intakeId;
    private LocalDate date;
    private MedicationsEntity medication;
    private MedicationIntakeEntity intake;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        medicationId = UUID.randomUUID();
        intakeId = UUID.randomUUID();
        date = LocalDate.now();

        medication = new MedicationsEntity();
        medication.setId(medicationId);
        medication.setUserId(userId);
        medication.setName("Test Medication");
        medication.setDays(new Integer[]{1, 2, 3, 4, 5, 6, 7});
        medication.setIntakePeriods("MORNING,EVENING");
        medication.setIntakeTiming(IntakeTiming.IMMEDIATE);
        medication.setIsActive(true);
        medication.setRemainingQuantity(100);

        intake = new MedicationIntakeEntity();
        intake.setId(intakeId);
        intake.setMedication(medication);
        intake.setUserId(userId);
        intake.setIntakeDate(date);
        intake.setIntakeTime(LocalTime.of(8, 0));
        intake.setStatus(IntakeStatus.PENDING);
    }

    @Test
    void testGetDaily_Success() {
        // Given
        when(medicationRepository.findByUserId(userId)).thenReturn(Arrays.asList(medication));
        when(intakeRepository.existsByMedicationAndIntakeDateAndIntakeTime(any(), any(), any())).thenReturn(false);
        when(intakeRepository.save(any(MedicationIntakeEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(intakeRepository.findByUserIdAndIntakeDate(userId, date)).thenReturn(Arrays.asList(intake));

        // When
        List<MedicationIntakeEntity> results = dailyMedicationService.getDaily(userId, date);

        // Then
        assertNotNull(results);
        verify(medicationRepository).findByUserId(userId);
        verify(intakeRepository, atLeastOnce()).save(any(MedicationIntakeEntity.class));
        verify(intakeRepository).findByUserIdAndIntakeDate(userId, date);
    }

    @Test
    void testGetDaily_NoMedications() {
        // Given
        when(medicationRepository.findByUserId(userId)).thenReturn(Collections.emptyList());
        when(intakeRepository.findByUserIdAndIntakeDate(userId, date)).thenReturn(Collections.emptyList());

        // When
        List<MedicationIntakeEntity> results = dailyMedicationService.getDaily(userId, date);

        // Then
        assertNotNull(results);
        assertTrue(results.isEmpty());
        verify(medicationRepository).findByUserId(userId);
        verify(intakeRepository).findByUserIdAndIntakeDate(userId, date);
    }

    @Test
    void testGetDailyForUser_Success() {
        // Given
        UUID requesterId = userId;
        // When requesterId == userId, validateAccess() returns immediately without checking caregiver
        when(medicationRepository.findByUserId(userId)).thenReturn(Arrays.asList(medication));
        when(intakeRepository.existsByMedicationAndIntakeDateAndIntakeTime(any(), any(), any())).thenReturn(false);
        when(intakeRepository.save(any(MedicationIntakeEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(intakeRepository.findByUserIdAndIntakeDate(userId, date)).thenReturn(Arrays.asList(intake));

        // When
        List<MedicationIntakeEntity> results = dailyMedicationService.getDailyForUser(userId, requesterId, date);

        // Then
        assertNotNull(results);
        // Note: When requesterId == userId, validateAccess() returns immediately without checking caregiver
        verify(careRequestRepository, never()).findByCaregiverIdAndPatientIdAndStatus(
                any(UUID.class), any(UUID.class), any(RequestStatus.class));
    }

    @Test
    void testGetDailyForUser_Unauthorized() {
        // Given
        UUID requesterId = UUID.randomUUID();
        when(careRequestRepository.findByCaregiverIdAndPatientIdAndStatus(
                requesterId, userId, RequestStatus.ACCEPTED)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(AccessDeniedException.class, () -> {
            dailyMedicationService.getDailyForUser(userId, requesterId, date);
        });

        verify(careRequestRepository).findByCaregiverIdAndPatientIdAndStatus(
                requesterId, userId, RequestStatus.ACCEPTED);
    }

    @Test
    void testMarkAsTaken_Success() {
        // Given
        when(intakeRepository.findWithMedicationById(intakeId)).thenReturn(Optional.of(intake));

        // When
        dailyMedicationService.markAsTaken(intakeId, userId);

        // Then
        assertEquals(IntakeStatus.TAKEN, intake.getStatus());
        assertNotNull(intake.getTakenAt());
        verify(intakeRepository).findWithMedicationById(intakeId);
        // Note: The service uses @Transactional which auto-saves entity changes, but in unit tests with mocks,
        // we can't verify save() since it's not explicitly called. The entity state is modified directly.
    }

    @Test
    void testMarkAsTaken_AlreadyTaken() {
        // Given
        intake.setStatus(IntakeStatus.TAKEN);
        when(intakeRepository.findWithMedicationById(intakeId)).thenReturn(Optional.of(intake));

        // When
        dailyMedicationService.markAsTaken(intakeId, userId);

        // Then
        verify(intakeRepository).findWithMedicationById(intakeId);
        verify(intakeRepository, never()).save(any(MedicationIntakeEntity.class));
    }

    @Test
    void testMarkAsTaken_NotFound() {
        // Given
        when(intakeRepository.findWithMedicationById(intakeId)).thenReturn(Optional.empty());
        when(intakeRepository.findById(intakeId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchElementException.class, () -> {
            dailyMedicationService.markAsTaken(intakeId, userId);
        });

        verify(intakeRepository).findWithMedicationById(intakeId);
        verify(intakeRepository).findById(intakeId);
    }

    @Test
    void testMarkAsTaken_Unauthorized() {
        // Given
        UUID otherUserId = UUID.randomUUID();
        when(intakeRepository.findWithMedicationById(intakeId)).thenReturn(Optional.of(intake));

        // When & Then
        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () -> {
            dailyMedicationService.markAsTaken(intakeId, otherUserId);
        });

        assertTrue(exception.getMessage().contains("Only the owner can mark medication as taken"));
        verify(intakeRepository).findWithMedicationById(intakeId);
        verify(intakeRepository, never()).save(any(MedicationIntakeEntity.class));
    }

    @Test
    void testMarkAsTaken_DecreasesQuantity() {
        // Given
        medication.setRemainingQuantity(10);
        when(intakeRepository.findWithMedicationById(intakeId)).thenReturn(Optional.of(intake));

        // When
        dailyMedicationService.markAsTaken(intakeId, userId);

        // Then
        assertEquals(9, medication.getRemainingQuantity());
        verify(intakeRepository).findWithMedicationById(intakeId);
        // Note: The service uses @Transactional which auto-saves entity changes, but in unit tests with mocks,
        // we can't verify save() since it's not explicitly called. The entity state is modified directly.
    }
}

