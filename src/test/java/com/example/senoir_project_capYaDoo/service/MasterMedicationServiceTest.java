package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.dto.MedicationName.MasterMedicationNameResponse;
import com.example.senoir_project_capYaDoo.dto.SearchMedication.MedicationSearchResponse;
import com.example.senoir_project_capYaDoo.entity.MasterMedicationEntity;
import com.example.senoir_project_capYaDoo.repository.MasterMedicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MasterMedicationServiceTest {

    @Mock
    private MasterMedicationRepository masterMedicationRepository;

    @InjectMocks
    private MasterMedicationService masterMedicationService;

    private MasterMedicationEntity masterMedication;
    private UUID masterMedicationId;

    @BeforeEach
    void setUp() {
        masterMedicationId = UUID.randomUUID();
        masterMedication = new MasterMedicationEntity();
        masterMedication.setId(masterMedicationId);
        masterMedication.setTradenameTh("ยาทดสอบ");
        masterMedication.setTradenameEn("Test Medication");
        masterMedication.setBasicDoseForm("Tablet");
        masterMedication.setDoseFormTh("เม็ด");
        masterMedication.setDoseFormEn("Tablet");
        masterMedication.setCategoryUse("Category");
        masterMedication.setLegislationClass("Class");
        masterMedication.setIndication("Indication");
        masterMedication.setApprovalDate(LocalDate.now());
        masterMedication.setValidityDate(LocalDate.now());
        masterMedication.setLicenseeName("Licensee");
    }

    @Test
    void testSearchMedication_Success() {
        // Given
        String keyword = "Test";
        when(masterMedicationRepository.searchByTradename(keyword))
                .thenReturn(Arrays.asList(masterMedication));

        // When
        List<MedicationSearchResponse> results = masterMedicationService.searchMedication(keyword);

        // Then
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(masterMedicationId, results.get(0).getId());
        assertEquals(masterMedication.getTradenameTh(), results.get(0).getTradenameTh());
        assertEquals(masterMedication.getTradenameEn(), results.get(0).getTradenameEn());
        verify(masterMedicationRepository).searchByTradename(keyword);
    }

    @Test
    void testSearchMedication_EmptyResults() {
        // Given
        String keyword = "Nonexistent";
        when(masterMedicationRepository.searchByTradename(keyword))
                .thenReturn(Arrays.asList());

        // When
        List<MedicationSearchResponse> results = masterMedicationService.searchMedication(keyword);

        // Then
        assertNotNull(results);
        assertTrue(results.isEmpty());
        verify(masterMedicationRepository).searchByTradename(keyword);
    }

    @Test
    void testGetAllMedicationNames_Success() {
        // Given
        when(masterMedicationRepository.findAll())
                .thenReturn(Arrays.asList(masterMedication));

        // When
        List<MasterMedicationNameResponse> results = masterMedicationService.getAllMedicationNames();

        // Then
        assertNotNull(results);
        assertEquals(1, results.size());
        assertEquals(masterMedicationId, results.get(0).getId());
        assertEquals(masterMedication.getTradenameTh(), results.get(0).getTradenameTh());
        assertEquals(masterMedication.getTradenameEn(), results.get(0).getTradenameEn());
        verify(masterMedicationRepository).findAll();
    }

    @Test
    void testGetAllMedicationNames_EmptyList() {
        // Given
        when(masterMedicationRepository.findAll())
                .thenReturn(Arrays.asList());

        // When
        List<MasterMedicationNameResponse> results = masterMedicationService.getAllMedicationNames();

        // Then
        assertNotNull(results);
        assertTrue(results.isEmpty());
        verify(masterMedicationRepository).findAll();
    }
}

