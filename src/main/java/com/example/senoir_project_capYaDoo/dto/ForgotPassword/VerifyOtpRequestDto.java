package com.example.senoir_project_capYaDoo.dto.ForgotPassword;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyOtpRequestDto {
    private String phoneNumber;
    private String otpCode;
}

