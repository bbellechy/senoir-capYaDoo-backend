package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.dto.InteractionCheckResponse;
import com.example.senoir_project_capYaDoo.entity.MasterMedicationEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationsEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationBoxEntity;
import com.example.senoir_project_capYaDoo.entity.MedicationBoxItemEntity;
import com.example.senoir_project_capYaDoo.entity.DrugInteractionEntity;
import com.example.senoir_project_capYaDoo.repository.MasterMedicationRepository;
import com.example.senoir_project_capYaDoo.repository.MedicationRepository;
import com.example.senoir_project_capYaDoo.repository.MedicationBoxRepository;
import com.example.senoir_project_capYaDoo.repository.DrugInteractionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DrugInteractionService {

    private final MedicationRepository medicationRepository;
    private final MedicationBoxRepository medicationBoxRepository;
    private final MasterMedicationRepository masterMedicationRepository;
    private final DrugInteractionRepository drugInteractionRepository;

    public InteractionCheckResponse checkInteraction(UUID userId, String newMedicationName, UUID newMasterMedicationId) {
        
        // Find existing master medication IDs for user
        List<UUID> existingMasterIds = getExistingMasterIdsForUser(userId);

        if (existingMasterIds.isEmpty()) {
            return new InteractionCheckResponse(false, "No current medications to interact with.", Collections.emptyList());
        }

        List<DrugInteractionEntity> interactions = new ArrayList<>();

        if (newMasterMedicationId != null) {
            interactions = drugInteractionRepository.findInteractionsByNewDrugAndExistingDrugs(newMasterMedicationId, existingMasterIds);
        } else if (newMedicationName != null && !newMedicationName.isBlank()) {
            List<MasterMedicationEntity> possibleMasters = masterMedicationRepository.searchByTradename(newMedicationName.trim());
            for (MasterMedicationEntity master : possibleMasters) {
                interactions.addAll(drugInteractionRepository.findInteractionsByNewDrugAndExistingDrugs(master.getId(), existingMasterIds));
            }
        }

        if (interactions.isEmpty()) {
            return new InteractionCheckResponse(false, "No interactions found with your current medications.", Collections.emptyList());
        }

        List<String> interactingMedicationNames = new ArrayList<>();
        StringBuilder descriptionBuilder = new StringBuilder();

        for (DrugInteractionEntity interaction : interactions) {
            UUID matchedExistingId = null;
            if (existingMasterIds.contains(interaction.getDrugA().getId())) {
                matchedExistingId = interaction.getDrugA().getId();
            } else if (existingMasterIds.contains(interaction.getDrugB().getId())) {
                matchedExistingId = interaction.getDrugB().getId();
            }

            if (matchedExistingId != null) {
                Optional<MasterMedicationEntity> matchedMaster = masterMedicationRepository.findById(matchedExistingId);
                if (matchedMaster.isPresent()) {
                    String name = matchedMaster.get().getTradenameEn();
                    if (name == null || name.isBlank()) name = matchedMaster.get().getTradenameTh();
                    if (name != null) interactingMedicationNames.add(name);
                }
            }

            if (interaction.getDescription() != null && !interaction.getDescription().isBlank()) {
                descriptionBuilder.append("- ").append(interaction.getDescription()).append("\n");
            }
            if (interaction.getRecommendation() != null && !interaction.getRecommendation().isBlank()) {
                descriptionBuilder.append("  คำแนะนำ: ").append(interaction.getRecommendation()).append("\n");
            }
        }

        interactingMedicationNames = interactingMedicationNames.stream().distinct().collect(Collectors.toList());

        String interactionsStr = descriptionBuilder.toString().trim();
        String message = "ยานี้อาจมีปฏิกิริยากับ " + String.join(", ", interactingMedicationNames) + " ที่คุณกำลังทานอยู่\n";
        if (!interactionsStr.isEmpty()) {
            message += "\nรายละเอียด:\n" + interactionsStr;
        }

        return new InteractionCheckResponse(true, message.trim(), interactingMedicationNames);
    }

    private List<UUID> getExistingMasterIdsForUser(UUID userId) {
        Set<UUID> ids = new HashSet<>();
        // 1. From general medications
        List<MedicationsEntity> activeMeds = medicationRepository.findByUserIdAndIsActiveTrue(userId);
        for (MedicationsEntity med : activeMeds) {
            if (med.getMasterMedicationEntity() != null) {
                ids.add(med.getMasterMedicationEntity().getId());
            } 
        }

        // 2. From medication boxes
        List<MedicationBoxEntity> boxes = medicationBoxRepository.findAllByCreatedBy(userId);
        for (MedicationBoxEntity box : boxes) {
            if (box.getItems() != null) {
                for (MedicationBoxItemEntity item : box.getItems()) {
                    if (item.getMasterMedication() != null) {
                        ids.add(item.getMasterMedication().getId());
                    }
                }
            }
        }

        return new ArrayList<>(ids);
    }
}
