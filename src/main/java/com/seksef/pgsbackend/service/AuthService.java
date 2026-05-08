package com.seksef.pgsbackend.service;

import com.seksef.pgsbackend.dto.request.LoginRequest;
import com.seksef.pgsbackend.dto.request.RegisterRequest;
import com.seksef.pgsbackend.dto.response.AuthResponse;
import com.seksef.pgsbackend.entity.CompanyProfile;
import com.seksef.pgsbackend.entity.StudentProfile;
import com.seksef.pgsbackend.entity.SupervisorProfile;
import com.seksef.pgsbackend.entity.User;
import com.seksef.pgsbackend.enums.Role;
import com.seksef.pgsbackend.exception.BadRequestException;
import com.seksef.pgsbackend.repository.CompanyProfileRepository;
import com.seksef.pgsbackend.repository.StudentProfileRepository;
import com.seksef.pgsbackend.repository.SupervisorProfileRepository;
import com.seksef.pgsbackend.repository.UserRepository;
import com.seksef.pgsbackend.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final CompanyProfileRepository companyProfileRepository;
    private final SupervisorProfileRepository supervisorProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        if (request.getRole() == Role.ADMIN) {
            throw new BadRequestException("Cannot self-register as ADMIN");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(request.getRole())
                .build();
        userRepository.save(user);

        switch (request.getRole()) {
            case STUDENT -> studentProfileRepository.save(StudentProfile.builder()
                    .user(user)
                    .studentNumber(request.getStudentNumber())
                    .university(request.getUniversity())
                    .specialization(request.getSpecialization())
                    .phone(request.getPhone())
                    .build());
            case COMPANY -> {
                if (request.getCompanyName() == null || request.getCompanyName().isBlank()) {
                    throw new BadRequestException("Company name is required");
                }
                companyProfileRepository.save(CompanyProfile.builder()
                        .user(user)
                        .companyName(request.getCompanyName())
                        .industry(request.getIndustry())
                        .website(request.getWebsite())
                        .phone(request.getPhone())
                        .build());
            }
            case SUPERVISOR -> supervisorProfileRepository.save(SupervisorProfile.builder()
                    .user(user)
                    .department(request.getDepartment())
                    .phone(request.getPhone())
                    .build());
        }

        String token = jwtTokenProvider.generateToken(user);
        return buildAuthResponse(user, token);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();
        String token = jwtTokenProvider.generateToken(user);
        return buildAuthResponse(user, token);
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .build();
    }
}
