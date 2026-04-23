package com.example.senoir_project_capYaDoo.dto.ForgotPassword;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResetPasswordRequestDto {
    private String resetToken;
    private String newPassword;
    private String confirmNewPassword;
}

