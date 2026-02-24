package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.SymptomRecord.SymptomRecordRequest;
import com.example.senoir_project_capYaDoo.dto.SymptomRecord.SymptomRecordResponse;
import com.example.senoir_project_capYaDoo.service.SymptomRecordService;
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

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = SymptomRecordController.class, excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration.class
})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
class SymptomRecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private SymptomRecordService symptomRecordService;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID symptomId;
    private UUID userId;
    private SymptomRecordRequest request;
    private SymptomRecordResponse response;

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

        response = new SymptomRecordResponse(
                symptomId,
                LocalDate.now(),
                LocalTime.of(10, 30),
                "Test Medication",
                5,
                "Headache",
                userId
        );
    }

    @Test
    void testCreate_Success() throws Exception {
        // Given
        when(symptomRecordService.create(any(SymptomRecordRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/symptoms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(symptomId.toString()))
                .andExpect(jsonPath("$.symptom").value("Headache"));

        verify(symptomRecordService).create(any(SymptomRecordRequest.class));
    }

    @Test
    void testUpdate_Success() throws Exception {
        // Given
        when(symptomRecordService.update(any(UUID.class), any(SymptomRecordRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/symptoms/{id}", symptomId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(symptomId.toString()));

        verify(symptomRecordService).update(eq(symptomId), any(SymptomRecordRequest.class));
    }

    @Test
    void testDelete_Success() throws Exception {
        // Given
        doNothing().when(symptomRecordService).delete(any(UUID.class));

        // When & Then
        mockMvc.perform(delete("/api/symptoms/{id}", symptomId))
                .andExpect(status().isNoContent());

        verify(symptomRecordService).delete(symptomId);
    }

    @Test
    void testGetSymptoms_AllSymptoms() throws Exception {
        // Given
        List<SymptomRecordResponse> responses = Arrays.asList(response);
        when(symptomRecordService.getSymptoms(any(UUID.class), any())).thenReturn(responses);

        // When & Then
        mockMvc.perform(get("/api/symptoms/user/{userId}", userId)
                        .param("userId", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(symptomId.toString()));

        verify(symptomRecordService).getSymptoms(userId, null);
    }

    @Test
    void testGetSymptoms_SingleSymptom() throws Exception {
        // Given
        List<SymptomRecordResponse> responses = Arrays.asList(response);
        when(symptomRecordService.getSymptoms(any(UUID.class), any(UUID.class))).thenReturn(responses);

        // When & Then
        mockMvc.perform(get("/api/symptoms/user/{userId}", userId)
                        .param("userId", userId.toString())
                        .param("symptomId", symptomId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(symptomId.toString()));

        verify(symptomRecordService).getSymptoms(userId, symptomId);
    }
}

