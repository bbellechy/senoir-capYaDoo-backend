package com.example.senoir_project_capYaDoo.dto.Profile;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class ProfileResponse {
    private UUID id;
    private String username;
    private String fullName;
    private String phoneNumber;
}
