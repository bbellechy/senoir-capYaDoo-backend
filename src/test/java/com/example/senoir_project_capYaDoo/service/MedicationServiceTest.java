package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.constants.IntakePeriod;
import com.example.senoir_project_capYaDoo.constants.IntakeTiming;
import com.example.senoir_project_capYaDoo.dto.AddMedication.MedicationRequest;
import com.example.senoir_project_capYaDoo.entity.MasterMedicationEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationsEntity;
import com.example.senoir_project_capYaDoo.repository.MasterMedicationRepository;
import com.example.senoir_project_capYaDoo.repository.MedicationRepository;
import com.example.senoir_project_capYaDoo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicationServiceTest {

    @Mock
    private MedicationRepository medicationRepository;

    @Mock
    private MasterMedicationRepository masterMedicationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MedicationService medicationService;

    private MedicationRequest medicationRequest;
    private UUID userId;
    private UUID medicationId;
    private MedicationsEntity medication;
    private MasterMedicationEntity masterMedication;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        medicationId = UUID.randomUUID();

        medicationRequest = new MedicationRequest();
        medicationRequest.setName("Test Medication");
        medicationRequest.setDosage(BigDecimal.valueOf(1));
        medicationRequest.setUnit("เม็ด");
        medicationRequest.setTimesPerDay(2);
        medicationRequest.setIntakeTiming(IntakeTiming.IMMEDIATE);
        medicationRequest.setIntakePeriods(Arrays.asList(IntakePeriod.MORNING, IntakePeriod.EVENING));
        medicationRequest.setDays(Arrays.asList(1, 2, 3, 4, 5));
        medicationRequest.setRemainingQuantity(100);
        medicationRequest.setStartDate(LocalDate.now());
        medicationRequest.setUserId(userId);

        medication = new MedicationsEntity();
        medication.setId(medicationId);
        medication.setUserId(userId);
        medication.setName("Test Medication");
        medication.setIsActive(true);

        masterMedication = new MasterMedicationEntity();
        masterMedication.setId(UUID.randomUUID());
    }

    @Test
    void testCreateMedication_Success() {
        // Given
        when(medicationRepository.save(any(MedicationsEntity.class))).thenAnswer(invocation -> {
            MedicationsEntity med = invocation.getArgument(0);
            med.setId(medicationId);
            return med;
        });

        // When
        MedicationsEntity result = medicationService.createMedication(medicationRequest);

        // Then
        assertNotNull(result);
        assertEquals(medicationId, result.getId());
        verify(medicationRepository).save(any(MedicationsEntity.class));
    }

    @Test
    void testCreateMedication_WithMasterId() {
        // Given
        UUID masterId = UUID.randomUUID();
        medicationRequest.setMasterId(masterId);
        when(masterMedicationRepository.findById(masterId)).thenReturn(Optional.of(masterMedication));
        when(medicationRepository.save(any(MedicationsEntity.class))).thenAnswer(invocation -> {
            MedicationsEntity med = invocation.getArgument(0);
            med.setId(medicationId);
            return med;
        });

        // When
        MedicationsEntity result = medicationService.createMedication(medicationRequest);

        // Then
        assertNotNull(result);
        verify(masterMedicationRepository).findById(masterId);
        verify(medicationRepository).save(any(MedicationsEntity.class));
    }

    @Test
    void testCreateMedication_MasterNotFound() {
        // Given
        UUID masterId = UUID.randomUUID();
        medicationRequest.setMasterId(masterId);
        when(masterMedicationRepository.findById(masterId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            medicationService.createMedication(medicationRequest);
        });

        assertEquals("Master medication not found", exception.getMessage());
        verify(masterMedicationRepository).findById(masterId);
        verify(medicationRepository, never()).save(any(MedicationsEntity.class));
    }

    @Test
    void testCreateMedication_UserIdRequired() {
        // Given
        medicationRequest.setUserId(null);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            medicationService.createMedication(medicationRequest);
        });

        assertEquals("userId is required", exception.getMessage());
        verify(medicationRepository, never()).save(any(MedicationsEntity.class));
    }

    @Test
    void testCreateMedication_DaysRequired() {
        // Given
        medicationRequest.setDays(null);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            medicationService.createMedication(medicationRequest);
        });

        assertEquals("days is required (1=Mon ... 7=Sun)", exception.getMessage());
        verify(medicationRepository, never()).save(any(MedicationsEntity.class));
    }

    @Test
    void testCreateMedication_RemainingQuantityRequired() {
        // Given
        medicationRequest.setRemainingQuantity(null);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            medicationService.createMedication(medicationRequest);
        });

        assertEquals("remainingQuantity is required", exception.getMessage());
        verify(medicationRepository, never()).save(any(MedicationsEntity.class));
    }

    @Test
    void testCreateMedication_IntakePeriodsRequired() {
        // Given
        medicationRequest.setIntakePeriods(null);

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            medicationService.createMedication(medicationRequest);
        });

        assertEquals("intakePeriods is required (MORNING/NOON/EVENING/BEDTIME)", exception.getMessage());
        verify(medicationRepository, never()).save(any(MedicationsEntity.class));
    }

    @Test
    void testUpdateMedication_Success() {
        // Given
        when(medicationRepository.findByIdAndUserId(medicationId, userId))
                .thenReturn(Optional.of(medication));
        when(medicationRepository.save(any(MedicationsEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        MedicationsEntity result = medicationService.updateMedication(medicationId, userId, medicationRequest);

        // Then
        assertNotNull(result);
        verify(medicationRepository).findByIdAndUserId(medicationId, userId);
        verify(medicationRepository).save(medication);
    }

    @Test
    void testUpdateMedication_NotFound() {
        // Given
        when(medicationRepository.findByIdAndUserId(medicationId, userId))
                .thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            medicationService.updateMedication(medicationId, userId, medicationRequest);
        });

        assertEquals("Medication not found", exception.getMessage());
        verify(medicationRepository).findByIdAndUserId(medicationId, userId);
        verify(medicationRepository, never()).save(any(MedicationsEntity.class));
    }

    @Test
    void testDeleteMedication_Success() {
        // Given
        when(medicationRepository.findById(medicationId)).thenReturn(Optional.of(medication));
        when(medicationRepository.save(any(MedicationsEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        medicationService.deleteMedication(medicationId);

        // Then
        assertFalse(medication.getIsActive());
        assertNotNull(medication.getDeletedAt());
        verify(medicationRepository).findById(medicationId);
        verify(medicationRepository).save(medication);
    }

    @Test
    void testDeleteMedication_NotFound() {
        // Given
        when(medicationRepository.findById(medicationId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            medicationService.deleteMedication(medicationId);
        });

        assertEquals("Medication not found", exception.getMessage());
        verify(medicationRepository).findById(medicationId);
        verify(medicationRepository, never()).save(any(MedicationsEntity.class));
    }

    @Test
    void testSearchMedication_WithKeyword() {
        // Given
        String keyword = "Test";
        when(medicationRepository.findByUserIdAndNameContainingIgnoreCase(userId, keyword))
                .thenReturn(Arrays.asList(medication));

        // When
        List<MedicationsEntity> results = medicationService.searchMedication(userId, keyword);

        // Then
        assertNotNull(results);
        assertEquals(1, results.size());
        verify(medicationRepository).findByUserIdAndNameContainingIgnoreCase(userId, keyword);
    }

    @Test
    void testSearchMedication_WithoutKeyword() {
        // Given
        when(medicationRepository.findByUserIdAndIsActiveTrue(userId))
                .thenReturn(Arrays.asList(medication));

        // When
        List<MedicationsEntity> results = medicationService.searchMedication(userId, null);

        // Then
        assertNotNull(results);
        assertEquals(1, results.size());
        verify(medicationRepository).findByUserIdAndIsActiveTrue(userId);
    }

    @Test
    void testSearchMedication_BlankKeyword() {
        // Given
        when(medicationRepository.findByUserIdAndIsActiveTrue(userId))
                .thenReturn(Arrays.asList(medication));

        // When
        List<MedicationsEntity> results = medicationService.searchMedication(userId, "   ");

        // Then
        assertNotNull(results);
        assertEquals(1, results.size());
        verify(medicationRepository).findByUserIdAndIsActiveTrue(userId);
    }

    @Test
    void testGetMedicationById_Success() {
        // Given
        when(medicationRepository.findByIdAndUserId(medicationId, userId))
                .thenReturn(Optional.of(medication));

        // When
        MedicationsEntity result = medicationService.getMedicationById(medicationId, userId);

        // Then
        assertNotNull(result);
        assertEquals(medicationId, result.getId());
        verify(medicationRepository).findByIdAndUserId(medicationId, userId);
    }

    @Test
    void testGetMedicationById_NotFound() {
        // Given
        when(medicationRepository.findByIdAndUserId(medicationId, userId))
                .thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            medicationService.getMedicationById(medicationId, userId);
        });

        assertEquals("Medication not found", exception.getMessage());
        verify(medicationRepository).findByIdAndUserId(medicationId, userId);
    }

    @Test
    void testCreateMedication_NoStartDate_DefaultsToToday() {
        // Given
        medicationRequest.setStartDate(null);
        when(medicationRepository.save(any(MedicationsEntity.class))).thenAnswer(i -> i.getArgument(0));

        // When
        MedicationsEntity result = medicationService.createMedication(medicationRequest);

        // Then
        assertEquals(LocalDate.now(), result.getStartDate());
    }

    @Test
    void testSearchMedication_Keyword_FiltersInactive() {
        // Given
        String keyword = "test";
        MedicationsEntity inactiveMed = new MedicationsEntity();
        inactiveMed.setName("test 1");
        inactiveMed.setIsActive(false);
        
        MedicationsEntity activeMed = new MedicationsEntity();
        activeMed.setName("test 2");
        activeMed.setIsActive(true);

        when(medicationRepository.findByUserIdAndNameContainingIgnoreCase(userId, keyword))
                .thenReturn(Arrays.asList(inactiveMed, activeMed));

        // When
        List<MedicationsEntity> results = medicationService.searchMedication(userId, keyword);

        // Then
        assertEquals(1, results.size());
        assertEquals("test 2", results.get(0).getName());
    }
}

