package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.dto.MedicationName.MasterMedicationNameResponse;
import com.example.senoir_project_capYaDoo.dto.SearchMedication.MedicationSearchResponse;
import com.example.senoir_project_capYaDoo.entity.MasterMedicationEntity;
import com.example.senoir_project_capYaDoo.repository.MasterMedicationRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MasterMedicationService {

    private final MasterMedicationRepository masterMedicationRepository;

    public MasterMedicationService(MasterMedicationRepository masterMedicationRepository) {
        this.masterMedicationRepository = masterMedicationRepository;
    }

    public List<MedicationSearchResponse> searchMedication(String keyword) {

        List<MasterMedicationEntity> results =
                masterMedicationRepository.searchByTradename(keyword);

        return results.stream().map(m -> {
            MedicationSearchResponse dto = new MedicationSearchResponse();
            dto.setId(m.getId());
            dto.setTradenameTh(m.getTradenameTh());
            dto.setTradenameEn(m.getTradenameEn());
            dto.setBasicDoseForm(m.getBasicDoseForm());
            dto.setDoseFormTh(m.getDoseFormTh());
            dto.setDoseFormEn(m.getDoseFormEn());
            dto.setCategoryUse(m.getCategoryUse());
            dto.setLegislationClass(m.getLegislationClass());
            dto.setIndication(m.getIndication());
            dto.setApprovalDate(m.getApprovalDate());
            dto.setValidityDate(m.getValidityDate());
            dto.setLicenseeName(m.getLicenseeName());
            return dto;
        }).collect(Collectors.toList());

    }
    public List<MasterMedicationNameResponse> getAllMedicationNames() {

        List<MasterMedicationEntity> medications = masterMedicationRepository.findAll();

        return medications.stream()
                .map(med -> new MasterMedicationNameResponse(
                        med.getId(),
                        med.getTradenameTh(),
                        med.getTradenameEn()
                ))
                .toList();
    }
}
