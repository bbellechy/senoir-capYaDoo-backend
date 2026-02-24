package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.MedicationName.MasterMedicationNameResponse;
import com.example.senoir_project_capYaDoo.dto.SearchMedication.MedicationSearchResponse;
import com.example.senoir_project_capYaDoo.service.MasterMedicationService;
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

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = MasterMedicationController.class, excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration.class
})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
class MasterMedicationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private MasterMedicationService masterMedicationService;

    private UUID masterMedicationId;
    private MedicationSearchResponse searchResponse;
    private MasterMedicationNameResponse nameResponse;

    @BeforeEach
    void setUp() {
        masterMedicationId = UUID.randomUUID();
        searchResponse = new MedicationSearchResponse();
        searchResponse.setId(masterMedicationId);
        searchResponse.setTradenameTh("ยาทดสอบ");
        searchResponse.setTradenameEn("Test Medication");

        nameResponse = new MasterMedicationNameResponse(masterMedicationId, "ยาทดสอบ", "Test Medication");
    }

    @Test
    void testSearchMedication_Success() throws Exception {
        // Given
        List<MedicationSearchResponse> responses = Arrays.asList(searchResponse);
        when(masterMedicationService.searchMedication(anyString())).thenReturn(responses);

        // When & Then
        mockMvc.perform(get("/api/master-medications/search")
                        .param("keyword", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(masterMedicationId.toString()))
                .andExpect(jsonPath("$[0].tradenameTh").value("ยาทดสอบ"))
                .andExpect(jsonPath("$[0].tradenameEn").value("Test Medication"));

        verify(masterMedicationService).searchMedication("Test");
    }

    @Test
    void testGetAllMedications_Success() throws Exception {
        // Given
        List<MasterMedicationNameResponse> responses = Arrays.asList(nameResponse);
        when(masterMedicationService.getAllMedicationNames()).thenReturn(responses);

        // When & Then
        mockMvc.perform(get("/api/master-medications"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(masterMedicationId.toString()))
                .andExpect(jsonPath("$[0].tradenameTh").value("ยาทดสอบ"))
                .andExpect(jsonPath("$[0].tradenameEn").value("Test Medication"));

        verify(masterMedicationService).getAllMedicationNames();
    }
}

