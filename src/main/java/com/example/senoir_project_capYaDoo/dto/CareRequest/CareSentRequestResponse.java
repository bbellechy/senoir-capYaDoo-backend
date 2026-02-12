package com.example.senoir_project_capYaDoo.dto.CareRequest;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class CareSentRequestResponse {
    private UUID id;
    private String patientUsername;
    private String status;
}


