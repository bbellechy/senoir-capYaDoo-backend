package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.constants.RequestStatus;
import com.example.senoir_project_capYaDoo.dto.CareRequest.CareRequestResponse;
import com.example.senoir_project_capYaDoo.dto.CareRequest.CareSentRequestResponse;
import com.example.senoir_project_capYaDoo.entity.CareRequestEntity;
import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.CareRequestRepository;
import com.example.senoir_project_capYaDoo.repository.UserRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CareRequestServiceTest {

    @Mock
    private CareRequestRepository careRequestRepository;

    @Mock
    private UserRepository usersRepository;

    @Mock
    private SecurityUtil securityUtil;

    @InjectMocks
    private CareRequestService careRequestService;

    private UsersEntity caregiver;
    private UsersEntity patient;
    private CareRequestEntity careRequest;
    private UUID requestId;

    @BeforeEach
    void setUp() {
        caregiver = new UsersEntity();
        caregiver.setId(UUID.randomUUID());
        caregiver.setUsername("caregiver");

        patient = new UsersEntity();
        patient.setId(UUID.randomUUID());
        patient.setUsername("patient");

        requestId = UUID.randomUUID();
        careRequest = new CareRequestEntity();
        careRequest.setId(requestId);
        careRequest.setCaregiver(caregiver);
        careRequest.setPatient(patient);
        careRequest.setStatus(RequestStatus.PENDING);
    }

    @Test
    void testSendCareRequest_Success() {
        // Given
        String patientUsername = "patient";
        when(securityUtil.getCurrentUser()).thenReturn(caregiver);
        when(usersRepository.findByUsername(patientUsername)).thenReturn(Optional.of(patient));
        when(careRequestRepository.save(any(CareRequestEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        careRequestService.sendCareRequest(patientUsername);

        // Then
        verify(securityUtil).getCurrentUser();
        verify(usersRepository).findByUsername(patientUsername);
        verify(careRequestRepository).save(any(CareRequestEntity.class));
    }

    @Test
    void testSendCareRequest_PatientNotFound() {
        // Given
        String patientUsername = "nonexistent";
        when(securityUtil.getCurrentUser()).thenReturn(caregiver);
        when(usersRepository.findByUsername(patientUsername)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            careRequestService.sendCareRequest(patientUsername);
        });

        assertEquals("User not found", exception.getMessage());
        verify(securityUtil).getCurrentUser();
        verify(usersRepository).findByUsername(patientUsername);
        verify(careRequestRepository, never()).save(any(CareRequestEntity.class));
    }

    @Test
    void testGetPendingRequests_Success() {
        // Given
        when(securityUtil.getCurrentUser()).thenReturn(patient);
        when(careRequestRepository.findByPatientAndStatus(patient, RequestStatus.PENDING))
                .thenReturn(Arrays.asList(careRequest));

        // When
        List<CareRequestResponse> responses = careRequestService.getPendingRequests();

        // Then
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(requestId, responses.get(0).getId());
        assertEquals(caregiver.getUsername(), responses.get(0).getCaregiverUsername());
        assertEquals(RequestStatus.PENDING.name(), responses.get(0).getStatus());
        verify(securityUtil).getCurrentUser();
        verify(careRequestRepository).findByPatientAndStatus(patient, RequestStatus.PENDING);
    }

    @Test
    void testGetSentPendingRequests_Success() {
        // Given
        when(securityUtil.getCurrentUser()).thenReturn(caregiver);
        when(careRequestRepository.findByCaregiverAndStatus(caregiver, RequestStatus.PENDING))
                .thenReturn(Arrays.asList(careRequest));

        // When
        List<CareSentRequestResponse> responses = careRequestService.getSentPendingRequests();

        // Then
        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(requestId, responses.get(0).getId());
        assertEquals(patient.getUsername(), responses.get(0).getPatientUsername());
        assertEquals(RequestStatus.PENDING.name(), responses.get(0).getStatus());
        verify(securityUtil).getCurrentUser();
        verify(careRequestRepository).findByCaregiverAndStatus(caregiver, RequestStatus.PENDING);
    }

    @Test
    void testRespond_Accept() {
        // Given
        when(securityUtil.getCurrentUser()).thenReturn(patient);
        when(careRequestRepository.findById(requestId)).thenReturn(Optional.of(careRequest));
        when(careRequestRepository.save(any(CareRequestEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        careRequestService.respond(requestId, true);

        // Then
        assertEquals(RequestStatus.ACCEPTED, careRequest.getStatus());
        verify(securityUtil).getCurrentUser();
        verify(careRequestRepository).findById(requestId);
        verify(careRequestRepository).save(careRequest);
    }

    @Test
    void testRespond_Reject() {
        // Given
        when(securityUtil.getCurrentUser()).thenReturn(patient);
        when(careRequestRepository.findById(requestId)).thenReturn(Optional.of(careRequest));
        when(careRequestRepository.save(any(CareRequestEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        careRequestService.respond(requestId, false);

        // Then
        assertEquals(RequestStatus.REJECTED, careRequest.getStatus());
        verify(securityUtil).getCurrentUser();
        verify(careRequestRepository).findById(requestId);
        verify(careRequestRepository).save(careRequest);
    }

    @Test
    void testRespond_RequestNotFound() {
        // Given
        when(securityUtil.getCurrentUser()).thenReturn(patient);
        when(careRequestRepository.findById(requestId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            careRequestService.respond(requestId, true);
        });

        assertEquals("Request not found", exception.getMessage());
        verify(securityUtil).getCurrentUser();
        verify(careRequestRepository).findById(requestId);
        verify(careRequestRepository, never()).save(any(CareRequestEntity.class));
    }

    @Test
    void testRespond_Unauthorized() {
        // Given
        UsersEntity otherPatient = new UsersEntity();
        otherPatient.setId(UUID.randomUUID());
        when(securityUtil.getCurrentUser()).thenReturn(otherPatient);
        when(careRequestRepository.findById(requestId)).thenReturn(Optional.of(careRequest));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            careRequestService.respond(requestId, true);
        });

        assertEquals("Unauthorized", exception.getMessage());
        verify(securityUtil).getCurrentUser();
        verify(careRequestRepository).findById(requestId);
        verify(careRequestRepository, never()).save(any(CareRequestEntity.class));
    }

    @Test
    void testCancelSentRequest_Success() {
        // Given
        when(securityUtil.getCurrentUser()).thenReturn(caregiver);
        when(careRequestRepository.findById(requestId)).thenReturn(Optional.of(careRequest));

        // When
        careRequestService.cancelSentRequest(requestId);

        // Then
        verify(securityUtil).getCurrentUser();
        verify(careRequestRepository).findById(requestId);
        verify(careRequestRepository).delete(careRequest);
    }

    @Test
    void testCancelSentRequest_RequestNotFound() {
        // Given
        when(securityUtil.getCurrentUser()).thenReturn(caregiver);
        when(careRequestRepository.findById(requestId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            careRequestService.cancelSentRequest(requestId);
        });

        assertEquals("Request not found", exception.getMessage());
        verify(securityUtil).getCurrentUser();
        verify(careRequestRepository).findById(requestId);
        verify(careRequestRepository, never()).delete(any(CareRequestEntity.class));
    }

    @Test
    void testCancelSentRequest_Unauthorized() {
        // Given
        UsersEntity otherCaregiver = new UsersEntity();
        otherCaregiver.setId(UUID.randomUUID());
        when(securityUtil.getCurrentUser()).thenReturn(otherCaregiver);
        when(careRequestRepository.findById(requestId)).thenReturn(Optional.of(careRequest));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            careRequestService.cancelSentRequest(requestId);
        });

        assertEquals("Unauthorized", exception.getMessage());
        verify(securityUtil).getCurrentUser();
        verify(careRequestRepository).findById(requestId);
        verify(careRequestRepository, never()).delete(any(CareRequestEntity.class));
    }

    @Test
    void testCancelSentRequest_NotPending() {
        // Given
        careRequest.setStatus(RequestStatus.ACCEPTED);
        when(securityUtil.getCurrentUser()).thenReturn(caregiver);
        when(careRequestRepository.findById(requestId)).thenReturn(Optional.of(careRequest));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            careRequestService.cancelSentRequest(requestId);
        });

        assertEquals("Cannot cancel non-pending request", exception.getMessage());
        verify(securityUtil).getCurrentUser();
        verify(careRequestRepository).findById(requestId);
        verify(careRequestRepository, never()).delete(any(CareRequestEntity.class));
    }
}

