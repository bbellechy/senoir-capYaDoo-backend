package com.example.senoir_project_capYaDoo.dto.CaregiverPatient;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class CaregiverPatientResponse {
    private UUID patientId;
    private String username;
    private String fullName;
}
