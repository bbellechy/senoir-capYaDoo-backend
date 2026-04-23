package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.dto.InteractionCheckResponse;
import com.example.senoir_project_capYaDoo.entity.DrugInteractionEntity;
import com.example.senoir_project_capYaDoo.entity.MasterMedicationEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationBoxEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationBoxItemEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationsEntity;
import com.example.senoir_project_capYaDoo.repository.DrugInteractionRepository;
import com.example.senoir_project_capYaDoo.repository.MasterMedicationRepository;
import com.example.senoir_project_capYaDoo.repository.MedicationBoxRepository;
import com.example.senoir_project_capYaDoo.repository.MedicationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class DrugInteractionServiceTest {

    @Mock
    private MedicationRepository medicationRepository;

    @Mock
    private MedicationBoxRepository medicationBoxRepository;

    @Mock
    private MasterMedicationRepository masterMedicationRepository;

    @Mock
    private DrugInteractionRepository drugInteractionRepository;

    @InjectMocks
    private DrugInteractionService drugInteractionService;

    private UUID userId;
    private UUID masterMedicationId;
    private String drugName;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        masterMedicationId = UUID.randomUUID();
        drugName = "Aspirin";
    }

    @Test
    void checkInteraction_NoExistingMeds() {
        when(medicationRepository.findByUserIdAndIsActiveTrue(userId)).thenReturn(Collections.emptyList());
        when(medicationBoxRepository.findAllByCreatedBy(userId)).thenReturn(Collections.emptyList());

        InteractionCheckResponse response = drugInteractionService.checkInteraction(userId, drugName, null);

        assertFalse(response.isHasInteraction());
        assertEquals("No current medications to interact with.", response.getMessage());
        assertTrue(response.getInteractingMedications().isEmpty());
    }

    @Test
    void checkInteraction_NoInteractionsFound_WithMasterId() {
        // Setup existing medications
        UUID existingMasterId = UUID.randomUUID();
        MasterMedicationEntity existingMaster = new MasterMedicationEntity();
        existingMaster.setId(existingMasterId);

        MedicationsEntity med = new MedicationsEntity();
        med.setMasterMedicationEntity(existingMaster);
        when(medicationRepository.findByUserIdAndIsActiveTrue(userId)).thenReturn(List.of(med));
        when(medicationBoxRepository.findAllByCreatedBy(userId)).thenReturn(Collections.emptyList());

        // Setup check
        when(drugInteractionRepository.findInteractionsByNewDrugAndExistingDrugs(eq(masterMedicationId), anyList()))
                .thenReturn(Collections.emptyList());

        InteractionCheckResponse response = drugInteractionService.checkInteraction(userId, null, masterMedicationId);

        assertFalse(response.isHasInteraction());
        assertEquals("No interactions found with your current medications.", response.getMessage());
    }

    @Test
    void checkInteraction_FoundInteractions_WithName() {
        // Setup existing medications
        UUID existingMasterId = UUID.randomUUID();
        MasterMedicationEntity existingMaster = new MasterMedicationEntity();
        existingMaster.setId(existingMasterId);
        existingMaster.setTradenameEn("Warfarin");

        MedicationsEntity med = new MedicationsEntity();
        med.setMasterMedicationEntity(existingMaster);
        when(medicationRepository.findByUserIdAndIsActiveTrue(userId)).thenReturn(List.of(med));
        when(medicationBoxRepository.findAllByCreatedBy(userId)).thenReturn(Collections.emptyList());

        // Setup search for new drug name
        MasterMedicationEntity searchedMaster = new MasterMedicationEntity();
        searchedMaster.setId(masterMedicationId);
        when(masterMedicationRepository.searchByTradename(drugName)).thenReturn(List.of(searchedMaster));

        // Setup found interaction
        DrugInteractionEntity interaction = new DrugInteractionEntity();
        interaction.setDrugA(searchedMaster);
        interaction.setDrugB(existingMaster);
        interaction.setDescription("Risk of bleeding");
        interaction.setRecommendation("Monitor INR");
        
        when(drugInteractionRepository.findInteractionsByNewDrugAndExistingDrugs(eq(masterMedicationId), anyList()))
                .thenReturn(List.of(interaction));
        
        when(masterMedicationRepository.findById(existingMasterId)).thenReturn(Optional.of(existingMaster));

        InteractionCheckResponse response = drugInteractionService.checkInteraction(userId, drugName, null);

        assertTrue(response.isHasInteraction());
        assertTrue(response.getMessage().contains("Warfarin"));
        assertTrue(response.getMessage().contains("Risk of bleeding"));
        assertTrue(response.getInteractingMedications().contains("Warfarin"));
    }

    @Test
    void checkInteraction_WithMedicationBoxItems() {
        // Setup existing medications in box
        UUID existingMasterId = UUID.randomUUID();
        MasterMedicationEntity existingMaster = new MasterMedicationEntity();
        existingMaster.setId(existingMasterId);
        existingMaster.setTradenameEn("Ibuprofen");

        MedicationBoxItemEntity item = new MedicationBoxItemEntity();
        item.setMasterMedication(existingMaster);
        
        MedicationBoxEntity box = new MedicationBoxEntity();
        box.setItems(new HashSet<>(List.of(item)));

        when(medicationRepository.findByUserIdAndIsActiveTrue(userId)).thenReturn(Collections.emptyList());
        when(medicationBoxRepository.findAllByCreatedBy(userId)).thenReturn(List.of(box));

        // Setup interaction
        when(drugInteractionRepository.findInteractionsByNewDrugAndExistingDrugs(eq(masterMedicationId), anyList()))
                .thenReturn(Collections.emptyList());

        InteractionCheckResponse response = drugInteractionService.checkInteraction(userId, null, masterMedicationId);

        assertFalse(response.isHasInteraction());
        verify(drugInteractionRepository).findInteractionsByNewDrugAndExistingDrugs(eq(masterMedicationId), argThat(list -> list.contains(existingMasterId)));
    }

    @Test
    void checkInteraction_FoundInteractions_ThaiNameFallback_AndNullFields() {
        // Setup existing medications
        UUID existingMasterId = UUID.randomUUID();
        MasterMedicationEntity existingMaster = new MasterMedicationEntity();
        existingMaster.setId(existingMasterId);
        existingMaster.setTradenameEn(null);
        existingMaster.setTradenameTh("ยาพารา");

        MedicationsEntity med = new MedicationsEntity();
        med.setMasterMedicationEntity(existingMaster);
        when(medicationRepository.findByUserIdAndIsActiveTrue(userId)).thenReturn(List.of(med));
        when(medicationBoxRepository.findAllByCreatedBy(userId)).thenReturn(Collections.emptyList());

        // Setup interaction with null description/recommendation
        DrugInteractionEntity interaction = new DrugInteractionEntity();
        interaction.setDrugA(existingMaster);
        interaction.setDrugB(existingMaster);
        interaction.setDescription(null);
        interaction.setRecommendation("");

        when(drugInteractionRepository.findInteractionsByNewDrugAndExistingDrugs(any(), anyList()))
                .thenReturn(List.of(interaction));
        when(masterMedicationRepository.findById(existingMasterId)).thenReturn(Optional.of(existingMaster));

        InteractionCheckResponse response = drugInteractionService.checkInteraction(userId, null, existingMasterId);

        assertTrue(response.isHasInteraction());
        assertTrue(response.getInteractingMedications().contains("ยาพารา"));
    }
}
