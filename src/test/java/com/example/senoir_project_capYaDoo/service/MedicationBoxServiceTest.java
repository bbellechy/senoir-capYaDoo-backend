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
import com.example.senoir_project_capYaDoo.entity.MedicationsEntity;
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

    @Test
    void testAddMedication_WithMasterMedicationId() {
        // Given
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));
        when(masterMedicationRepository.findById(masterMedicationId)).thenReturn(Optional.of(masterMedication));
        when(medicationBoxRepository.save(any(MedicationBoxEntity.class))).thenReturn(box);

        // When
        MedicationBoxResponse response = medicationBoxService.addMedication(boxId, masterMedicationId, null, null, userId);

        // Then
        assertNotNull(response);
        verify(masterMedicationRepository).findById(masterMedicationId);
        verify(medicationBoxRepository, atLeastOnce()).save(box);
    }

    @Test
    void testAddMedication_WithMedicationName() {
        // Given
        String medicationName = "New Custom Med";
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));
        when(medicationBoxRepository.save(any(MedicationBoxEntity.class))).thenReturn(box);

        // When
        MedicationBoxResponse response = medicationBoxService.addMedication(boxId, null, medicationName, null, userId);

        // Then
        assertNotNull(response);
        verify(medicationBoxRepository, atLeastOnce()).save(box);
    }

    @Test
    void testAddMedication_AlreadyExists() {
        // Given
        MedicationBoxItemEntity existingItem = new MedicationBoxItemEntity();
        existingItem.setMasterMedication(masterMedication);
        box.getItems().add(existingItem);
        
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));
        when(masterMedicationRepository.findById(masterMedicationId)).thenReturn(Optional.of(masterMedication));

        // When
        MedicationBoxResponse response = medicationBoxService.addMedication(boxId, masterMedicationId, null, null, userId);

        // Then
        assertNotNull(response);
        verify(medicationBoxRepository, never()).save(any(MedicationBoxEntity.class));
    }

    @Test
    void testCreate_NoMedicationProvided_ThrowsException() {
        // Given
        MedicationBoxRequest request = new MedicationBoxRequest();
        request.setName("New Box");
        MedicationBoxItemRequest itemReq = new MedicationBoxItemRequest();
        // itemReq has no masterMedId and no medicationName
        request.setItems(List.of(itemReq));

        when(medicationBoxRepository.save(any(MedicationBoxEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            medicationBoxService.create(userId, request);
        });
    }

    @Test
    void testUpdate_BoxNotFound_ThrowsException() {
        // Given
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            medicationBoxService.update(boxId, userId, new MedicationBoxRequest());
        });
    }

    @Test
    void testDelete_BoxNotFound_ThrowsException() {
        // Given
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            medicationBoxService.delete(boxId, userId);
        });
    }

    @Test
    void testRemoveMedication_ItemNotFound_ThrowsException() {
        // Given
        UUID itemId = UUID.randomUUID();
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            medicationBoxService.removeMedication(boxId, itemId, userId);
        });
    }

    @Test
    void testAddMedication_MedicationNameBlank_ThrowsException() {
        // Given
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            medicationBoxService.addMedication(boxId, null, "   ", null, userId);
        });
    }

    @Test
    void testAddMedication_MasterNotFound_ThrowsException() {
        // Given
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));
        when(masterMedicationRepository.findById(masterMedicationId)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            medicationBoxService.addMedication(boxId, masterMedicationId, null, null, userId);
        });
    }

    @Test
    void testAddMedication_WithMedicationId_Success() {
        // Given
        UUID medId = UUID.randomUUID();
        MedicationsEntity userMed = new MedicationsEntity();
        userMed.setId(medId);
        userMed.setName("User Med");
        userMed.setMasterMedicationEntity(null);
        
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));
        when(medicationRepository.findByIdAndUserId(medId, userId)).thenReturn(Optional.of(userMed));
        when(medicationBoxRepository.save(any(MedicationBoxEntity.class))).thenAnswer(i -> i.getArgument(0));

        // When
        MedicationBoxResponse response = medicationBoxService.addMedication(boxId, null, null, medId, userId);

        // Then
        assertNotNull(response);
        verify(medicationBoxRepository, atLeastOnce()).save(any(MedicationBoxEntity.class));
    }

    @Test
    void testRemoveMedication_Success() {
        // Given
        UUID itemId = UUID.randomUUID();
        MedicationBoxItemEntity item = new MedicationBoxItemEntity();
        item.setId(itemId);
        box.getItems().add(item);
        
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));
        when(medicationBoxRepository.save(any(MedicationBoxEntity.class))).thenAnswer(i -> i.getArgument(0));

        // When
        MedicationBoxResponse response = medicationBoxService.removeMedication(boxId, itemId, userId);

        // Then
        assertNotNull(response);
        assertTrue(box.getItems().isEmpty());
    }

    @Test
    void testCreate_WithMasterMedication() {
        // Given
        UUID masterId = UUID.randomUUID();
        MedicationBoxItemRequest itemRequest = new MedicationBoxItemRequest();
        itemRequest.setMasterMedicationId(masterId);
        request.setItems(Arrays.asList(itemRequest));

        MasterMedicationEntity master = new MasterMedicationEntity();
        master.setId(masterId);
        when(masterMedicationRepository.findById(masterId)).thenReturn(Optional.of(master));
        when(medicationBoxRepository.save(any(MedicationBoxEntity.class))).thenAnswer(i -> i.getArgument(0));

        // When
        MedicationBoxResponse response = medicationBoxService.create(userId, request);

        // Then
        assertNotNull(response);
    }

    @Test
    void testAddMedication_WithMasterMedication() {
        // Given
        UUID masterId = UUID.randomUUID();
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));
        when(masterMedicationRepository.findById(masterId)).thenReturn(Optional.of(new MasterMedicationEntity()));
        // Note: We need to stub findByIdAndCreatedBy twice because it's called twice in addMedication
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));

        // When
        MedicationBoxResponse response = medicationBoxService.addMedication(boxId, masterId, null, null, userId);

        // Then
    }

    @Test
    void testUpdate_FullUpdate() {
        // Given
        request.setName("New Box Name");
        request.setDescription("New Description");
        
        MedicationBoxItemRequest newItemReq = new MedicationBoxItemRequest();
        newItemReq.setMedicationName("New Custom Med");
        request.setItems(Arrays.asList(newItemReq));

        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));

        // When
        MedicationBoxResponse response = medicationBoxService.update(boxId, userId, request);

        // Then
        assertEquals("New Box Name", box.getName());
        assertEquals("New Description", box.getDescription());
        assertEquals(1, box.getItems().size());
        assertEquals("New Custom Med", box.getItems().iterator().next().getMedicationName());
    }

    @Test
    void testAddMedication_CustomMedication() {
        // Given
        UUID customMedId = UUID.randomUUID();
        MedicationsEntity customMed = new MedicationsEntity();
        customMed.setId(customMedId);
        customMed.setName("Custom Medication Name");
        customMed.setMasterMedicationEntity(null);

        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));
        when(medicationRepository.findByIdAndUserId(customMedId, userId)).thenReturn(Optional.of(customMed));
        // Note: Called twice in addMedication loop
        when(medicationBoxRepository.findByIdAndCreatedBy(boxId, userId)).thenReturn(Optional.of(box));

        // When
        MedicationBoxResponse response = medicationBoxService.addMedication(boxId, null, null, customMedId, userId);

        // Then
        assertNotNull(response);
    }
}

