package com.example.senoir_project_capYaDoo.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class InteractionCheckResponse {
    private boolean hasInteraction;
    private String message;
    private List<String> interactingMedications;
}
