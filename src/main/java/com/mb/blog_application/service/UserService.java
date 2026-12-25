package com.mb.blog_application.service;

import com.mb.blog_application.dto.RegisterDTO;
import com.mb.blog_application.entity.Role;
import com.mb.blog_application.entity.User;
import com.mb.blog_application.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User register(RegisterDTO dto) {
        String email = dto.getEmail().trim();

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("This email is already registered");
        }
        if (dto.getPassword() == null || dto.getPassword().length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }

        User user = new User();
        user.setName(dto.getName().trim());
        user.setEmail(email);
        // Hashes the password.
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(Role.AUTHOR);          // public sign-up is always AUTHOR
        return userRepository.save(user);
    }
}