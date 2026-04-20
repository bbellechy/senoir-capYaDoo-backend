package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.common.UsernameAlreadyExistsException;
import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.UserRepository;
import com.example.senoir_project_capYaDoo.util.PhoneNumberUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public void register(String username, String fullName, String rawPhoneNumber, String password) {
        String phoneNumber = PhoneNumberUtil.normalizeThaiPhoneNumber(rawPhoneNumber);

        // 1. ตรวจ username ซ้ำ
        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyExistsException(username);
        }

        if (userRepository.existsByPhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException("Phone number is already registered");
        }

        // 2. hash password
        String hashedPassword = passwordEncoder.encode(password);

        // 3. สร้าง User
        UsersEntity user = new UsersEntity();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setPhoneNumber(phoneNumber);
        user.setPassword(hashedPassword);

        // 4. save
        userRepository.save(user);
    }
}
