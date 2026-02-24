package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.CaregiverPatient.CaregiverPatientResponse;
import com.example.senoir_project_capYaDoo.service.CareRelationshipService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.senoir_project_capYaDoo.config.TestSecurityConfig;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = CaregiverController.class, excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration.class
})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
class CaregiverControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CareRelationshipService careRelationshipService;

    private UUID patientId;
    private CaregiverPatientResponse patientResponse;

    @BeforeEach
    void setUp() {
        patientId = UUID.randomUUID();
        patientResponse = new CaregiverPatientResponse(patientId, "patient", "Patient Name");
    }

    @Test
    void testGetMyPatients_Success() throws Exception {
        // Given
        List<CaregiverPatientResponse> responses = Arrays.asList(patientResponse);
        when(careRelationshipService.getMyPatients()).thenReturn(responses);

        // When & Then
        mockMvc.perform(get("/api/caregiver/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].patientId").value(patientId.toString()))
                .andExpect(jsonPath("$[0].username").value("patient"))
                .andExpect(jsonPath("$[0].fullName").value("Patient Name"));

        verify(careRelationshipService).getMyPatients();
    }

    @Test
    void testDeletePatient_Success() throws Exception {
        // Given
        doNothing().when(careRelationshipService).deletePatient(any(UUID.class));

        // When & Then
        mockMvc.perform(delete("/api/caregiver/patients/{patientId}", patientId))
                .andExpect(status().isNoContent());

        verify(careRelationshipService).deletePatient(patientId);
    }
}

