package com.seksef.pgsbackend.service;

import com.seksef.pgsbackend.dto.response.StatsResponse;
import com.seksef.pgsbackend.dto.response.UserResponse;
import com.seksef.pgsbackend.entity.User;
import com.seksef.pgsbackend.enums.ApplicationStatus;
import com.seksef.pgsbackend.enums.InternshipStatus;
import com.seksef.pgsbackend.enums.OfferStatus;
import com.seksef.pgsbackend.enums.Role;
import com.seksef.pgsbackend.exception.ResourceNotFoundException;
import com.seksef.pgsbackend.repository.ApplicationRepository;
import com.seksef.pgsbackend.repository.InternshipOfferRepository;
import com.seksef.pgsbackend.repository.InternshipRepository;
import com.seksef.pgsbackend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final InternshipOfferRepository offerRepository;
    private final ApplicationRepository applicationRepository;
    private final InternshipRepository internshipRepository;

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream().map(this::toUserResponse).toList();
    }

    public List<UserResponse> getUsersByRole(Role role) {
        return userRepository.findByRole(role).stream().map(this::toUserResponse).toList();
    }

    @Transactional
    public UserResponse toggleUserEnabled(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        user.setEnabled(!user.isEnabled());
        return toUserResponse(userRepository.save(user));
    }

    public StatsResponse getStats() {
        long totalUsers = userRepository.count();
        long students = userRepository.findByRole(Role.STUDENT).size();
        long companies = userRepository.findByRole(Role.COMPANY).size();
        long supervisors = userRepository.findByRole(Role.SUPERVISOR).size();
        long totalOffers = offerRepository.count();
        long activeOffers = offerRepository.findByStatus(OfferStatus.ACTIVE).size();
        long totalApplications = applicationRepository.count();
        long pending = applicationRepository.countByStatus(ApplicationStatus.PENDING);
        long accepted = applicationRepository.countByStatus(ApplicationStatus.ACCEPTED);
        long rejected = applicationRepository.countByStatus(ApplicationStatus.REJECTED);
        long totalInternships = internshipRepository.count();
        long ongoing = internshipRepository.countByStatus(InternshipStatus.ONGOING);
        long completed = internshipRepository.countByStatus(InternshipStatus.COMPLETED);

        return StatsResponse.builder()
                .totalUsers(totalUsers)
                .totalStudents(students)
                .totalCompanies(companies)
                .totalSupervisors(supervisors)
                .totalOffers(totalOffers)
                .activeOffers(activeOffers)
                .totalApplications(totalApplications)
                .pendingApplications(pending)
                .acceptedApplications(accepted)
                .rejectedApplications(rejected)
                .totalInternships(totalInternships)
                .ongoingInternships(ongoing)
                .completedInternships(completed)
                .build();
    }

    private UserResponse toUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .enabled(user.isEnabled())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
