package com.example.senoir_project_capYaDoo.dto.ChangePassword;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangePasswordRequestDto {
    private String oldPassword;
    private String newPassword;
    private String confirmNewPassword;
}