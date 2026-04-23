package com.example.senoir_project_capYaDoo.dto.register;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterRequestDto {
    private String username;
    private String fullName;
    private String phoneNumber;
    private String password;
}
