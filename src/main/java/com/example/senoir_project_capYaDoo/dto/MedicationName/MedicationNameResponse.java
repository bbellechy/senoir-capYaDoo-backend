package com.example.senoir_project_capYaDoo.dto.MedicationName;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class MedicationNameResponse {

    private UUID id;
    private String tradenameTh;
    private String tradenameEn;
}