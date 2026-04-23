package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.entity.MedicationIntakeEntity;
import com.example.senoir_project_capYaDoo.service.DailyMedicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.senoir_project_capYaDoo.config.TestSecurityConfig;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = DailyMedicationController.class, excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration.class
})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
class DailyMedicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DailyMedicationService dailyMedicationService;

    private UUID userId;
    private UUID intakeId;
    private LocalDate date;
    private MedicationIntakeEntity intake;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        intakeId = UUID.randomUUID();
        date = LocalDate.now();

        intake = new MedicationIntakeEntity();
        intake.setId(intakeId);
    }

    @Test
    void testGetDaily_Success() throws Exception {
        // Given
        List<MedicationIntakeEntity> intakes = Arrays.asList(intake);
        when(dailyMedicationService.getDailyForUser(any(UUID.class), any(UUID.class), any(LocalDate.class)))
                .thenReturn(intakes);

        // When & Then
        mockMvc.perform(get("/api/daily-medication")
                        .requestAttr("userId", userId)
                        .param("date", date.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(intakeId.toString()));

        verify(dailyMedicationService).getDailyForUser(userId, userId, date);
    }

    @Test
    void testGetDaily_WithUserId() throws Exception {
        // Given
        UUID targetUserId = UUID.randomUUID();
        List<MedicationIntakeEntity> intakes = Arrays.asList(intake);
        when(dailyMedicationService.getDailyForUser(any(UUID.class), any(UUID.class), any(LocalDate.class)))
                .thenReturn(intakes);

        // When & Then
        mockMvc.perform(get("/api/daily-medication")
                        .requestAttr("userId", userId)
                        .param("date", date.toString())
                        .param("userId", targetUserId.toString()))
                .andExpect(status().isOk());

        verify(dailyMedicationService).getDailyForUser(targetUserId, userId, date);
    }

    @Test
    void testTake_Success() throws Exception {
        // Given
        doNothing().when(dailyMedicationService).markAsTaken(any(UUID.class), any(UUID.class));

        // When & Then
        mockMvc.perform(post("/api/daily-medication/{id}/take", intakeId)
                        .requestAttr("userId", userId))
                .andExpect(status().isNoContent());

        verify(dailyMedicationService).markAsTaken(intakeId, userId);
    }

    @Test
    void testGetDaily_NoUserIdInRequest() throws Exception {
        mockMvc.perform(get("/api/daily-medication")
                        .param("date", date.toString()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testTake_NoUserIdInRequest() throws Exception {
        mockMvc.perform(post("/api/daily-medication/{id}/take", intakeId))
                .andExpect(status().isUnauthorized());
    }
}

