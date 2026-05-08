package com.seksef.pgsbackend.config;

import com.seksef.pgsbackend.entity.User;
import com.seksef.pgsbackend.enums.Role;
import com.seksef.pgsbackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.existsByEmail("admin@pgs.com")) return;

        userRepository.save(User.builder()
                .email("admin@pgs.com")
                .password(passwordEncoder.encode("admin123"))
                .firstName("Admin")
                .lastName("PGS")
                .role(Role.ADMIN)
                .build());
    }
}