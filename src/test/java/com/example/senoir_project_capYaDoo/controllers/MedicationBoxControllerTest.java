package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.MedicationBox.MedicationBoxRequest;
import com.example.senoir_project_capYaDoo.dto.MedicationBox.MedicationBoxResponse;
import com.example.senoir_project_capYaDoo.entity.MedicationIntakeEntity;
import com.example.senoir_project_capYaDoo.service.DailyMedicationService;
import com.example.senoir_project_capYaDoo.service.MedicationBoxService;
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
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = MedicationBoxController.class, excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration.class
})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
class MedicationBoxControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MedicationBoxService medicationBoxService;

    @MockBean
    private DailyMedicationService dailyMedicationService;

    @Autowired
    private ObjectMapper objectMapper;

    private UUID userId;
    private UUID boxId;
    private MedicationBoxRequest request;
    private MedicationBoxResponse response;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        boxId = UUID.randomUUID();

        request = new MedicationBoxRequest();
        request.setName("Test Box");
        request.setDescription("Test Description");

        response = new MedicationBoxResponse(
                boxId,
                "Test Box",
                "Test Description",
                null,
                null,
                null,
                null,
                null
        );
    }

    @Test
    void testCreate_Success() throws Exception {
        // Given
        when(medicationBoxService.create(any(UUID.class), any(MedicationBoxRequest.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/medication-boxes")
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(boxId.toString()))
                .andExpect(jsonPath("$.name").value("Test Box"));

        verify(medicationBoxService).create(eq(userId), any(MedicationBoxRequest.class));
    }

    @Test
    void testGetMyBoxes_Success() throws Exception {
        // Given
        List<MedicationBoxResponse> responses = Arrays.asList(response);
        when(medicationBoxService.getAllByUser(any(UUID.class), any(UUID.class))).thenReturn(responses);

        // When & Then
        mockMvc.perform(get("/api/medication-boxes")
                        .requestAttr("userId", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(boxId.toString()));

        verify(medicationBoxService).getAllByUser(userId, userId);
    }

    @Test
    void testGetMyBoxes_WithUserId() throws Exception {
        // Given
        UUID targetUserId = UUID.randomUUID();
        List<MedicationBoxResponse> responses = Arrays.asList(response);
        when(medicationBoxService.getAllByUser(any(UUID.class), any(UUID.class))).thenReturn(responses);

        // When & Then
        mockMvc.perform(get("/api/medication-boxes")
                        .requestAttr("userId", userId)
                        .param("userId", targetUserId.toString()))
                .andExpect(status().isOk());

        verify(medicationBoxService).getAllByUser(targetUserId, userId);
    }

    @Test
    void testGetById_Success() throws Exception {
        // Given
        when(medicationBoxService.getById(any(UUID.class), any(UUID.class), any(UUID.class))).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/medication-boxes/{id}", boxId)
                        .requestAttr("userId", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(boxId.toString()));

        verify(medicationBoxService).getById(boxId, userId, userId);
    }

    @Test
    void testUpdate_Success() throws Exception {
        // Given
        when(medicationBoxService.update(any(UUID.class), any(UUID.class), any(MedicationBoxRequest.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(put("/api/medication-boxes/{id}", boxId)
                        .requestAttr("userId", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(boxId.toString()));

        verify(medicationBoxService).update(eq(boxId), eq(userId), any(MedicationBoxRequest.class));
    }

    @Test
    void testDelete_Success() throws Exception {
        // Given
        doNothing().when(medicationBoxService).delete(any(UUID.class), any(UUID.class));

        // When & Then
        mockMvc.perform(delete("/api/medication-boxes/{id}", boxId)
                        .requestAttr("userId", userId))
                .andExpect(status().isNoContent());

        verify(medicationBoxService).delete(boxId, userId);
    }

    @Test
    void testAddMedication_Success() throws Exception {
        // Given
        UUID masterMedicationId = UUID.randomUUID();
        when(medicationBoxService.addMedication(any(UUID.class), any(), anyString(), any(), any(UUID.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(post("/api/medication-boxes/{boxId}/medications", boxId)
                        .requestAttr("userId", userId)
                        .param("masterMedicationId", masterMedicationId.toString()))
                .andExpect(status().isOk());

        verify(medicationBoxService).addMedication(eq(boxId), eq(masterMedicationId), isNull(), isNull(), eq(userId));
    }

    @Test
    void testRemoveMedication_Success() throws Exception {
        // Given
        UUID itemId = UUID.randomUUID();
        when(medicationBoxService.removeMedication(any(UUID.class), any(UUID.class), any(UUID.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(delete("/api/medication-boxes/{boxId}/medications/{itemId}", boxId, itemId)
                        .requestAttr("userId", userId))
                .andExpect(status().isOk());

        verify(medicationBoxService).removeMedication(boxId, itemId, userId);
    }

    @Test
    void testGetDailyForBox_Success() throws Exception {
        // Given
        LocalDate date = LocalDate.now();
        List<MedicationIntakeEntity> intakes = Arrays.asList(new MedicationIntakeEntity());
        when(dailyMedicationService.getDailyForBox(any(UUID.class), any(UUID.class), any(UUID.class), any(LocalDate.class)))
                .thenReturn(intakes);

        // When & Then
        mockMvc.perform(get("/api/medication-boxes/{boxId}/daily", boxId)
                        .requestAttr("userId", userId)
                        .param("date", date.toString()))
                .andExpect(status().isOk());

        verify(dailyMedicationService).getDailyForBox(boxId, userId, userId, date);
    }

    @Test
    void testTakeBox_Success() throws Exception {
        // Given
        LocalDate date = LocalDate.now();
        doNothing().when(dailyMedicationService).markBoxAsTaken(any(UUID.class), any(UUID.class), any(LocalDate.class), anyString());

        // When & Then
        mockMvc.perform(post("/api/medication-boxes/{boxId}/daily/take", boxId)
                        .requestAttr("userId", userId)
                        .param("date", date.toString()))
                .andExpect(status().isNoContent());

        verify(dailyMedicationService).markBoxAsTaken(boxId, userId, date, null);
    }

    @Test
    void testTakeBox_WithPeriod() throws Exception {
        // Given
        LocalDate date = LocalDate.now();
        doNothing().when(dailyMedicationService).markBoxAsTaken(any(UUID.class), any(UUID.class), any(LocalDate.class), anyString());

        // When & Then
        mockMvc.perform(post("/api/medication-boxes/{boxId}/daily/take", boxId)
                        .requestAttr("userId", userId)
                        .param("date", date.toString())
                        .param("period", "MORNING"))
                .andExpect(status().isNoContent());

        verify(dailyMedicationService).markBoxAsTaken(boxId, userId, date, "MORNING");
    }
}

