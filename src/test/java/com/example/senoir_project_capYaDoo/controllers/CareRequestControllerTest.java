package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.CareRequest.CareRequestCreateRequest;
import com.example.senoir_project_capYaDoo.dto.CareRequest.CareRequestResponse;
import com.example.senoir_project_capYaDoo.dto.CareRequest.CareSentRequestResponse;
import com.example.senoir_project_capYaDoo.service.CareRequestService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.senoir_project_capYaDoo.config.TestSecurityConfig;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = CareRequestController.class, excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration.class
})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
class CareRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CareRequestService careRequestService;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID requestId;
    private CareRequestCreateRequest createRequest;
    private CareRequestResponse careRequestResponse;
    private CareSentRequestResponse careSentRequestResponse;

    @BeforeEach
    void setUp() {
        requestId = UUID.randomUUID();
        createRequest = new CareRequestCreateRequest();
        createRequest.setUsername("patient");

        careRequestResponse = new CareRequestResponse(requestId, "caregiver", "PENDING");
        careSentRequestResponse = new CareSentRequestResponse(requestId, "patient", "PENDING");
    }

    @Test
    void testSendRequest_Success() throws Exception {
        // Given
        doNothing().when(careRequestService).sendCareRequest(anyString());

        // When & Then
        mockMvc.perform(post("/api/care/request")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk());

        verify(careRequestService).sendCareRequest("patient");
    }

    @Test
    void testGetRequests_Success() throws Exception {
        // Given
        List<CareRequestResponse> responses = Arrays.asList(careRequestResponse);
        when(careRequestService.getPendingRequests()).thenReturn(responses);

        // When & Then
        mockMvc.perform(get("/api/care/requests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(requestId.toString()))
                .andExpect(jsonPath("$[0].caregiverUsername").value("caregiver"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));

        verify(careRequestService).getPendingRequests();
    }

    @Test
    void testGetSentRequests_Success() throws Exception {
        // Given
        List<CareSentRequestResponse> responses = Arrays.asList(careSentRequestResponse);
        when(careRequestService.getSentPendingRequests()).thenReturn(responses);

        // When & Then
        mockMvc.perform(get("/api/care/sent-requests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(requestId.toString()))
                .andExpect(jsonPath("$[0].patientUsername").value("patient"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));

        verify(careRequestService).getSentPendingRequests();
    }

    @Test
    void testRespond_Accept() throws Exception {
        // Given
        doNothing().when(careRequestService).respond(any(UUID.class), anyBoolean());

        // When & Then
        mockMvc.perform(post("/api/care/requests/{id}/respond", requestId)
                        .param("accept", "true"))
                .andExpect(status().isOk());

        verify(careRequestService).respond(requestId, true);
    }

    @Test
    void testRespond_Reject() throws Exception {
        // Given
        doNothing().when(careRequestService).respond(any(UUID.class), anyBoolean());

        // When & Then
        mockMvc.perform(post("/api/care/requests/{id}/respond", requestId)
                        .param("accept", "false"))
                .andExpect(status().isOk());

        verify(careRequestService).respond(requestId, false);
    }

    @Test
    void testCancelSentRequest_Success() throws Exception {
        // Given
        doNothing().when(careRequestService).cancelSentRequest(any(UUID.class));

        // When & Then
        mockMvc.perform(delete("/api/care/sent-requests/{id}", requestId))
                .andExpect(status().isOk());

        verify(careRequestService).cancelSentRequest(requestId);
    }
}

