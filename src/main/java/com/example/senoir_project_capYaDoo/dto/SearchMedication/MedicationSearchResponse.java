package com.example.senoir_project_capYaDoo.dto.SearchMedication;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class MedicationSearchResponse {

    private UUID id;
    private String tradenameTh;
    private String tradenameEn;

    private String categoryUse;
    private String legislationClass;
    private String indication;
}
