package com.seksef.pgsbackend.dto.request;

import com.seksef.pgsbackend.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank @Email
    private String email;

    @NotBlank
    private String password;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @NotNull
    private Role role;

    // Student-specific
    private String studentNumber;
    private String university;
    private String specialization;

    // Company-specific
    private String companyName;
    private String industry;
    private String website;

    // Supervisor-specific
    private String department;

    private String phone;
}
