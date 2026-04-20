package com.example.senoir_project_capYaDoo.dto.register;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class RegisterResponseDto {
    private String message;
    private String username;
    private String fullName;
    private String phoneNumber;
}