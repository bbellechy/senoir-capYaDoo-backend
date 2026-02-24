package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.constants.RequestStatus;
import com.example.senoir_project_capYaDoo.dto.CaregiverPatient.CaregiverPatientResponse;
import com.example.senoir_project_capYaDoo.entity.CareRequestEntity;
import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.CareRequestRepository;
import com.example.senoir_project_capYaDoo.util.SecurityUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CareRelationshipServiceTest {

    @Mock
    private CareRequestRepository careRequestRepository;

    @Mock
    private SecurityUtil securityUtil;

    @InjectMocks
    private CareRelationshipService careRelationshipService;

    private UsersEntity caregiver;
    private UsersEntity patient;
    private CareRequestEntity careRequest;
    private UUID patientId;

    @BeforeEach
    void setUp() {
        caregiver = new UsersEntity();
        caregiver.setId(UUID.randomUUID());
        caregiver.setUsername("caregiver");

        patient = new UsersEntity();
        patientId = UUID.randomUUID();
        patient.setId(patientId);
        patient.setUsername("patient");
        patient.setFullName("Patient Name");

        careRequest = new CareRequestEntity();
        careRequest.setId(UUID.randomUUID());
        careRequest.setCaregiver(caregiver);
        careRequest.setPatient(patient);
        careRequest.setStatus(RequestStatus.ACCEPTED);
    }

    @Test
    void testGetMyPatients_Success() {
        // Given
        when(securityUtil.getCurrentUser()).thenReturn(caregiver);
        when(careRequestRepository.findByCaregiverAndStatus(caregiver, RequestStatus.ACCEPTED))
                .thenReturn(Arrays.asList(careRequest));

        // When
        List<CaregiverPatientResponse> responses = careRelationshipService.getMyPatients();

        // Then
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(patientId, responses.get(0).getPatientId());
        assertEquals(patient.getUsername(), responses.get(0).getUsername());
        assertEquals(patient.getFullName(), responses.get(0).getFullName());
        verify(securityUtil).getCurrentUser();
        verify(careRequestRepository).findByCaregiverAndStatus(caregiver, RequestStatus.ACCEPTED);
    }

    @Test
    void testGetMyPatients_EmptyList() {
        // Given
        when(securityUtil.getCurrentUser()).thenReturn(caregiver);
        when(careRequestRepository.findByCaregiverAndStatus(caregiver, RequestStatus.ACCEPTED))
                .thenReturn(Arrays.asList());

        // When
        List<CaregiverPatientResponse> responses = careRelationshipService.getMyPatients();

        // Then
        assertNotNull(responses);
        assertTrue(responses.isEmpty());
        verify(securityUtil).getCurrentUser();
        verify(careRequestRepository).findByCaregiverAndStatus(caregiver, RequestStatus.ACCEPTED);
    }

    @Test
    void testDeletePatient_Success() {
        // Given
        when(securityUtil.getCurrentUser()).thenReturn(caregiver);
        when(careRequestRepository.findByCaregiverIdAndPatientIdAndStatus(
                caregiver.getId(), patientId, RequestStatus.ACCEPTED))
                .thenReturn(Optional.of(careRequest));

        // When
        careRelationshipService.deletePatient(patientId);

        // Then
        verify(securityUtil).getCurrentUser();
        verify(careRequestRepository).findByCaregiverIdAndPatientIdAndStatus(
                caregiver.getId(), patientId, RequestStatus.ACCEPTED);
        verify(careRequestRepository).delete(careRequest);
    }

    @Test
    void testDeletePatient_RelationshipNotFound() {
        // Given
        when(securityUtil.getCurrentUser()).thenReturn(caregiver);
        when(careRequestRepository.findByCaregiverIdAndPatientIdAndStatus(
                caregiver.getId(), patientId, RequestStatus.ACCEPTED))
                .thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            careRelationshipService.deletePatient(patientId);
        });

        assertEquals("Care relationship not found", exception.getMessage());
        verify(securityUtil).getCurrentUser();
        verify(careRequestRepository).findByCaregiverIdAndPatientIdAndStatus(
                caregiver.getId(), patientId, RequestStatus.ACCEPTED);
        verify(careRequestRepository, never()).delete(any(CareRequestEntity.class));
    }
}

