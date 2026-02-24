package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.constants.IntakePeriod;
import com.example.senoir_project_capYaDoo.constants.IntakeTiming;
import com.example.senoir_project_capYaDoo.constants.RequestStatus;
import com.example.senoir_project_capYaDoo.dto.MedicationBox.MedicationBoxItemRequest;
import com.example.senoir_project_capYaDoo.dto.MedicationBox.MedicationBoxRequest;
import com.example.senoir_project_capYaDoo.dto.MedicationBox.MedicationBoxResponse;
import com.example.senoir_project_capYaDoo.entity.CareRequestEntity;
import com.example.senoir_project_capYaDoo.entity.MasterMedicationEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationBoxEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationBoxItemEntity;
import com.example.senoir_project_capYaDoo.repository.CareRequestRepository;
import com.example.senoir_project_capYaDoo.repository.MasterMedicationRepository;
import com.example.senoir_project_capYaDoo.repository.MedicationBoxRepository;
import com.example.senoir_project_capYaDoo.repository.MedicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MedicationBoxServiceTest {

    @Mock
    private MedicationBoxRepository medicationBoxRepository;

    @Mock
    private MasterMedicationRepository masterMedicationRepository;

    @Mock
    private MedicationRepository medicationRepository;

    @Mock
    private CareRequestRepository careRequestRepository;

    @InjectMocks
    private MedicationBoxService medicationBoxService;

    private UUID userId;
    private UUID boxId;
    private UUID masterMedicationId;
    private MedicationBoxRequest request;
    private MedicationBoxEntity box;
    private MasterMedicationEntity masterMedication;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        boxId = UUID.randomUUID();
        masterMedicationId = UUID.randomUUID();

        request = new MedicationBoxRequest();
        request.setName("Test Box");
        request.setDescription("Test Description");
        request.setDays(Arrays.asList(1, 2, 3));
        request.setIntakePeriods(Arrays.asList(IntakePeriod.MORNING, IntakePeriod.EVENING));
        request.setIntakeTiming(IntakeTiming.IMMEDIATE);

        box = new MedicationBoxEntity();
        box.setId(boxId);
        box.setName("Test Box");
        box.setDescription("Test Description");
        box.setCreatedBy(userId);
        box.setItems(new HashSet<>());

        masterMedication = new MasterMedicationEntity();
        masterMedication.setId(masterMedicationId);
        masterMedication.setTradenameTh("ยาทดสอบ");
        masterMedication.setTradenameEn("Test Medication");
    }

    @Test
    void testCreate_Success() {
        // Given
        MedicationBoxItemRequest itemRequest = new MedicationBoxItemRequest();
        itemRequest.setMasterMedicationId(masterMedicationId);
        request.setItems(Arrays.asList(itemRequest));

        when(masterMedicationRepository.findById(masterMedicationId)).thenReturn(Optional.of(masterMedication));
        when(medicationBoxRepository.save(any(MedicationBoxEntity.class))).thenAnswer(invocation -> {
            MedicationBoxEntity b = invocation.getArgument(0);
            b.setId(boxId);
            return b;
        });

        // When
        MedicationBoxResponse response = medicationBoxService.create(userId, request);

        // Then
        assertNotNull(response);
        verify(masterMedicationRepository).findById(masterMedicationId);
        verify(medicationBoxRepository, atLeastOnce()).save(any(MedicationBoxEntity.class));
    }

    @Test
    void testCreate_WithMedicationName() {
        // Given
        MedicationBoxItemRequest itemRequest = new MedicationBoxItemRequest();
        itemRequest.setMedicationName("Custom Medication");
        request.setItems(Arrays.asList(itemRequest));

        when(medicationBoxRepository.save(any(MedicationBoxEntity.class))).thenAnswer(invocation -> {
            MedicationBoxEntity b = invocation.getArgument(0);
            b.setId(boxId);
            return b;
        });

        // When
        MedicationBoxResponse response = medicationBoxService.create(userId, request);

        // Then
        assertNotNull(response);
        verify(medicationBoxRepository, atLeastOnce()).save(any(MedicationBoxEntity.class));
    }

    @Test
    void testCreate_MasterMedicationNotFound() {
        // Given
        MedicationBoxItemRequest itemRequest = new MedicationBoxItemRequest();
        itemRequest.setMasterMedicationId(masterMedicationId);
        request.setItems(Arrays.asList(itemRequest));

        when(masterMedicationRepository.findById(masterMedicationId)).thenReturn(Optional.empty());
        when(medicationBoxRepository.save(any(MedicationBoxEntity.class))).thenAnswer(invocation -> {
            MedicationBoxEntity b = invocation.getArgument(0);
            b.setId(boxId);
            return b;
        });

        // When & Then
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            medicationBoxService.create(userId, request);
        });

        assertTrue(exception.getMessage().contains("Master medication not found"));
        verify(masterMedicationRepository).findById(masterMedicationId);
        // Note: The service saves the box first (line 68) before validating items, so save is called
        verify(medicationBoxRepository, atLeastOnce()).save(any(MedicationBoxEntity.class));
    }

    @Test
    void testCreate_NoItemData() {
        // Given
        MedicationBoxItemRequest itemRequest = new MedicationBoxItemRequest();
        request.setItems(Arrays.asList(itemRequest));

        when(medicationBoxRepository.save(any(MedicationBoxEntity.class))).thenAnswer(invocation -> {
            MedicationBoxEntity b = invocation.getArgument(0);
            b.setId(boxId);
            return b;
        });

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            medicationBoxService.create(userId, request);
        });

        assertTrue(exception.getMessage().contains("Either masterMedicationId or medicationName must be provided"));
    }

    @Test
    void testGetAllByUser_Success() {
        // Given
        when(medicationBoxRepository.findAllByCreatedBy(userId)).thenReturn(Arrays.asList(box));

        // When
        List<MedicationBoxResponse> responses = medicationBoxService.getAllByUser(userId, userId);

        // Then
        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(medicationBoxRepository).findAllByCreatedBy(userId);
    }

    @Test
    void testGetAllByUser_Unauthorized() {
        // Given
        UUID otherUserId = UUID.randomUUID();
        when(careRequestRepository.findByCaregiverIdAndPatientIdAndStatus(
                otherUserId, userId, RequestStatus.ACCEPTED)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(AccessDeniedException.class, () -> {
            medicationBoxService.getAllByUser(userId, otherUserId);
        });

        // Note: validateAccess() throws exception before findAllByCreatedBy() is called
        verify(careRequestRepository).findByCaregiverIdAndPatientIdAndStatus(
                otherUserId, userId, RequestStatus.ACCEPTED);
        verify(medicationBoxRepository, never()).findAllByCreatedBy(any(UUID.class));
    }

    @Test
    void testGetById_Success() {
        // Given
        when(medicationBoxRepository.findById(boxId)).thenReturn(Optional.of(box));

        // When
        MedicationBoxResponse response = medicationBoxService.getById(boxId, userId, userId);

        // Then
        assertNotNull(response);
        verify(medicationBoxRepository).findById(boxId);
    }

    @Test
    void testGetById_NotFound() {
        // Given
        when(medicationBoxRepository.findById(boxId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            medicationBoxService.getById(boxId, userId, userId);
        });

        assertEquals("Medication box not found", exception.getMessage());
        verify(medicationBoxRepository).findById(boxId);
    }

    @Test
    void testUpdate_Success() {
        // Given
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));

        // When
        MedicationBoxResponse response = medicationBoxService.update(boxId, userId, request);

        // Then
        assertNotNull(response);
        verify(medicationBoxRepository).findByIdAndCreatedBy(boxId, userId);
        // Note: The service method doesn't explicitly call save() - changes are persisted via @Transactional
    }

    @Test
    void testUpdate_NotFound() {
        // Given
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            medicationBoxService.update(boxId, userId, request);
        });

        assertEquals("No permission or box not found", exception.getMessage());
        verify(medicationBoxRepository).findByIdAndCreatedBy(boxId, userId);
        verify(medicationBoxRepository, never()).save(any(MedicationBoxEntity.class));
    }

    @Test
    void testDelete_Success() {
        // Given
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));

        // When
        medicationBoxService.delete(boxId, userId);

        // Then
        verify(medicationBoxRepository).findByIdAndCreatedBy(boxId, userId);
        verify(medicationBoxRepository).delete(box);
    }

    @Test
    void testDelete_NotFound() {
        // Given
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            medicationBoxService.delete(boxId, userId);
        });

        assertEquals("No permission or medication box not found", exception.getMessage());
        verify(medicationBoxRepository).findByIdAndCreatedBy(boxId, userId);
        verify(medicationBoxRepository, never()).delete(any(MedicationBoxEntity.class));
    }
}

