package com.example.senoir_project_capYaDoo.dto.Profile;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileUpdateRequest {
    private String username;
    private String fullName;
    private String phoneNumber;
}

