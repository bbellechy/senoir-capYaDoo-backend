package com.example.senoir_project_capYaDoo.service;

import com.example.senoir_project_capYaDoo.common.UsernameAlreadyExistsException;
import com.example.senoir_project_capYaDoo.entity.UsersEntity;
import com.example.senoir_project_capYaDoo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public void register(String username, String fullName, String password) {

        // 1. ตรวจ username ซ้ำ
        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyExistsException(username);
        }

        // 2. hash password
        String hashedPassword = passwordEncoder.encode(password);

        // 3. สร้าง User
        UsersEntity user = new UsersEntity();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setPassword(hashedPassword);

        // 4. save
        userRepository.save(user);
    }
}
