package com.example.senoir_project_capYaDoo.dto.ForgotPassword;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class VerifyOtpResponseDto {
    private String message;
    private String resetToken;
}

