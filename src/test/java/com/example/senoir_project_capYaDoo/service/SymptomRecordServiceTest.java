package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.dto.SymptomRecord.SymptomRecordRequest;
import com.example.senoir_project_capYaDoo.dto.SymptomRecord.SymptomRecordResponse;
import com.example.senoir_project_capYaDoo.entity.SymptomRecordEntity;
import com.example.senoir_project_capYaDoo.repository.SymptomRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SymptomRecordServiceTest {

    @Mock
    private SymptomRecordRepository symptomRecordRepository;

    @InjectMocks
    private SymptomRecordService symptomRecordService;

    private SymptomRecordRequest request;
    private SymptomRecordEntity entity;
    private UUID symptomId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        symptomId = UUID.randomUUID();
        userId = UUID.randomUUID();

        request = new SymptomRecordRequest();
        request.setDate(LocalDate.now());
        request.setTime(LocalTime.of(10, 30));
        request.setMedicationName("Test Medication");
        request.setSeverityLevel(5);
        request.setSymptom("Headache");
        request.setUserId(userId);

        entity = new SymptomRecordEntity();
        entity.setId(symptomId);
        entity.setRecordDate(LocalDate.now());
        entity.setRecordTime(LocalTime.of(10, 30));
        entity.setMedicationName("Test Medication");
        entity.setSeverityLevel(5);
        entity.setSymptom("Headache");
        entity.setUserId(userId);
    }

    @Test
    void testCreate_Success() {
        // Given
        when(symptomRecordRepository.save(any(SymptomRecordEntity.class))).thenAnswer(invocation -> {
            SymptomRecordEntity e = invocation.getArgument(0);
            e.setId(symptomId);
            return e;
        });

        // When
        SymptomRecordResponse response = symptomRecordService.create(request);

        // Then
        assertNotNull(response);
        assertEquals(symptomId, response.getId());
        assertEquals(request.getDate(), response.getDate());
        assertEquals(request.getTime(), response.getTime());
        assertEquals(request.getMedicationName(), response.getMedicationName());
        assertEquals(request.getSeverityLevel(), response.getSeverityLevel());
        assertEquals(request.getSymptom(), response.getSymptom());
        assertEquals(request.getUserId(), response.getUserId());
        verify(symptomRecordRepository).save(any(SymptomRecordEntity.class));
    }

    @Test
    void testUpdate_Success() {
        // Given
        SymptomRecordRequest updateRequest = new SymptomRecordRequest();
        updateRequest.setDate(LocalDate.now().plusDays(1));
        updateRequest.setTime(LocalTime.of(14, 0));
        updateRequest.setMedicationName("Updated Medication");
        updateRequest.setSeverityLevel(7);
        updateRequest.setSymptom("Updated Symptom");
        updateRequest.setUserId(userId);

        when(symptomRecordRepository.findById(symptomId)).thenReturn(Optional.of(entity));
        when(symptomRecordRepository.save(any(SymptomRecordEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        SymptomRecordResponse response = symptomRecordService.update(symptomId, updateRequest);

        // Then
        assertNotNull(response);
        assertEquals(symptomId, response.getId());
        assertEquals(updateRequest.getDate(), response.getDate());
        assertEquals(updateRequest.getTime(), response.getTime());
        assertEquals(updateRequest.getMedicationName(), response.getMedicationName());
        assertEquals(updateRequest.getSeverityLevel(), response.getSeverityLevel());
        assertEquals(updateRequest.getSymptom(), response.getSymptom());
        verify(symptomRecordRepository).findById(symptomId);
        verify(symptomRecordRepository).save(entity);
    }

    @Test
    void testUpdate_NotFound() {
        // Given
        when(symptomRecordRepository.findById(symptomId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            symptomRecordService.update(symptomId, request);
        });

        assertEquals("Record not found", exception.getMessage());
        verify(symptomRecordRepository).findById(symptomId);
        verify(symptomRecordRepository, never()).save(any(SymptomRecordEntity.class));
    }

    @Test
    void testDelete_Success() {
        // Given
        // No setup needed for delete

        // When
        symptomRecordService.delete(symptomId);

        // Then
        verify(symptomRecordRepository).deleteById(symptomId);
    }

    @Test
    void testGetSymptoms_AllSymptoms() {
        // Given
        when(symptomRecordRepository.findByUserId(userId))
                .thenReturn(Arrays.asList(entity));

        // When
        List<SymptomRecordResponse> responses = symptomRecordService.getSymptoms(userId, null);

        // Then
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(symptomId, responses.get(0).getId());
        verify(symptomRecordRepository).findByUserId(userId);
        verify(symptomRecordRepository, never()).findByIdAndUserId(any(), any());
    }

    @Test
    void testGetSymptoms_SingleSymptom() {
        // Given
        when(symptomRecordRepository.findByIdAndUserId(symptomId, userId))
                .thenReturn(Optional.of(entity));

        // When
        List<SymptomRecordResponse> responses = symptomRecordService.getSymptoms(userId, symptomId);

        // Then
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(symptomId, responses.get(0).getId());
        verify(symptomRecordRepository).findByIdAndUserId(symptomId, userId);
        verify(symptomRecordRepository, never()).findByUserId(any());
    }

    @Test
    void testGetSymptoms_SingleSymptomNotFound() {
        // Given
        when(symptomRecordRepository.findByIdAndUserId(symptomId, userId))
                .thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            symptomRecordService.getSymptoms(userId, symptomId);
        });

        assertEquals("Symptom not found", exception.getMessage());
        verify(symptomRecordRepository).findByIdAndUserId(symptomId, userId);
    }

    @Test
    void testGetSymptoms_EmptyList() {
        // Given
        when(symptomRecordRepository.findByUserId(userId))
                .thenReturn(Arrays.asList());

        // When
        List<SymptomRecordResponse> responses = symptomRecordService.getSymptoms(userId, null);

        // Then
        assertNotNull(responses);
        assertTrue(responses.isEmpty());
        verify(symptomRecordRepository).findByUserId(userId);
    }
}

