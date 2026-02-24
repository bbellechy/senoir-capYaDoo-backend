package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.AddMedication.MedicationRequest;
import com.example.senoir_project_capYaDoo.entity.MedicationsEntity;
import com.example.senoir_project_capYaDoo.service.MedicationService;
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

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = MedicationController.class, excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration.class
})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
class MedicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MedicationService medicationService;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID userId;
    private UUID medicationId;
    private MedicationRequest medicationRequest;
    private MedicationsEntity medication;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        medicationId = UUID.randomUUID();

        medicationRequest = new MedicationRequest();
        medicationRequest.setName("Test Medication");

        medication = new MedicationsEntity();
        medication.setId(medicationId);
        medication.setName("Test Medication");
    }

    @Test
    void testCreateMedication_Success() throws Exception {
        // Given
        when(medicationService.createMedication(any(MedicationRequest.class))).thenReturn(medication);

        // When & Then
        mockMvc.perform(post("/api/medications/add")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(medicationRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(medicationId.toString()))
                .andExpect(jsonPath("$.name").value("Test Medication"));

        verify(medicationService).createMedication(any(MedicationRequest.class));
    }

    @Test
    void testUpdateMedication_Success() throws Exception {
        // Given
        when(medicationService.updateMedication(any(UUID.class), any(UUID.class), any(MedicationRequest.class)))
                .thenReturn(medication);

        // When & Then
        mockMvc.perform(put("/api/medications/{id}", medicationId)
                        .param("userId", userId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(medicationRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(medicationId.toString()));

        verify(medicationService).updateMedication(eq(medicationId), eq(userId), any(MedicationRequest.class));
    }

    @Test
    void testDeleteMedication_Success() throws Exception {
        // Given
        doNothing().when(medicationService).deleteMedication(any(UUID.class));

        // When & Then
        mockMvc.perform(delete("/api/medications/{id}", medicationId))
                .andExpect(status().isNoContent());

        verify(medicationService).deleteMedication(medicationId);
    }

    @Test
    void testSearchMedication_WithKeyword() throws Exception {
        // Given
        List<MedicationsEntity> medications = Arrays.asList(medication);
        when(medicationService.searchMedication(any(UUID.class), anyString())).thenReturn(medications);

        // When & Then
        mockMvc.perform(get("/api/medications/search")
                        .param("userId", userId.toString())
                        .param("keyword", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(medicationId.toString()));

        verify(medicationService).searchMedication(userId, "Test");
    }

    @Test
    void testSearchMedication_WithoutKeyword() throws Exception {
        // Given
        List<MedicationsEntity> medications = Arrays.asList(medication);
        when(medicationService.searchMedication(any(UUID.class), any())).thenReturn(medications);

        // When & Then
        mockMvc.perform(get("/api/medications/search")
                        .param("userId", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(medicationId.toString()));

        verify(medicationService).searchMedication(userId, null);
    }

    @Test
    void testGetMedicationById_Success() throws Exception {
        // Given
        when(medicationService.getMedicationById(any(UUID.class), any(UUID.class))).thenReturn(medication);

        // When & Then
        mockMvc.perform(get("/api/medications/{id}", medicationId)
                        .param("userId", userId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(medicationId.toString()));

        verify(medicationService).getMedicationById(medicationId, userId);
    }
}

