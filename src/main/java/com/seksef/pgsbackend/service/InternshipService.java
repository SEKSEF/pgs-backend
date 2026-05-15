package com.seksef.pgsbackend.service;

import com.seksef.pgsbackend.dto.request.CreateInternshipRequest;
import com.seksef.pgsbackend.dto.response.InternshipResponse;
import com.seksef.pgsbackend.entity.Application;
import com.seksef.pgsbackend.entity.Internship;
import com.seksef.pgsbackend.entity.StudentProfile;
import com.seksef.pgsbackend.entity.SupervisorProfile;
import com.seksef.pgsbackend.entity.User;
import com.seksef.pgsbackend.enums.ApplicationStatus;
import com.seksef.pgsbackend.enums.InternshipStatus;
import com.seksef.pgsbackend.exception.BadRequestException;
import com.seksef.pgsbackend.exception.ResourceNotFoundException;
import com.seksef.pgsbackend.repository.ApplicationRepository;
import com.seksef.pgsbackend.repository.InternshipRepository;
import com.seksef.pgsbackend.repository.StudentProfileRepository;
import com.seksef.pgsbackend.repository.SupervisorProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class InternshipService {

    private final InternshipRepository internshipRepository;
    private final ApplicationRepository applicationRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final SupervisorProfileRepository supervisorProfileRepository;

    @Transactional
    public InternshipResponse createInternship(CreateInternshipRequest request) {
        Application application = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + request.getApplicationId()));

        if (application.getStatus() != ApplicationStatus.ACCEPTED) {
            throw new BadRequestException("Application must be accepted before creating an internship");
        }

        SupervisorProfile supervisor = null;
        if (request.getSupervisorId() != null) {
            supervisor = supervisorProfileRepository.findByUserId(request.getSupervisorId())
                    .orElseThrow(() -> new ResourceNotFoundException("Supervisor not found: " + request.getSupervisorId()));
        }


        Internship internship = Internship.builder()
                .application(application)
                .supervisor(supervisor)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .build();
        return toResponse(internshipRepository.save(internship));
    }

    public InternshipResponse getById(Long id) {
        return toResponse(findInternship(id));
    }

    public List<InternshipResponse> getMyInternships(User user) {
        StudentProfile student = studentProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
        return internshipRepository.findAllByStudent(student)
                .stream().map(this::toResponse).toList();
    }

    public List<InternshipResponse> getMySupervisedInternships(User user) {
        SupervisorProfile supervisor = supervisorProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor profile not found"));
        return internshipRepository.findBySupervisor(supervisor)
                .stream().map(this::toResponse).toList();
    }

    public List<InternshipResponse> getAllInternships() {
        return internshipRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public InternshipResponse updateStatus(Long id, InternshipStatus status) {
        Internship internship = findInternship(id);
        internship.setStatus(status);
        return toResponse(internshipRepository.save(internship));
    }

    @Transactional
    public InternshipResponse addSupervisorNotes(Long id, String notes, User user) {
        Internship internship = findInternship(id);
        SupervisorProfile supervisor = supervisorProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor profile not found"));
        if (!internship.getSupervisor().getId().equals(supervisor.getId())) {
            throw new BadRequestException("You are not the supervisor of this internship");
        }
        internship.setSupervisorNotes(notes);
        return toResponse(internshipRepository.save(internship));
    }

    private Internship findInternship(Long id) {
        return internshipRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Internship not found: " + id));
    }

    public InternshipResponse toResponse(Internship internship) {
        User student = internship.getApplication().getStudent().getUser();
        String supervisorName = internship.getSupervisor() != null
                ? internship.getSupervisor().getUser().getFirstName() + " " + internship.getSupervisor().getUser().getLastName()
                : null;
        return InternshipResponse.builder()
                .id(internship.getId())
                .applicationId(internship.getApplication().getId())
                .studentName(student.getFirstName() + " " + student.getLastName())
                .studentEmail(student.getEmail())
                .offerTitle(internship.getApplication().getOffer().getTitle())
                .companyName(internship.getApplication().getOffer().getCompany().getCompanyName())
                .supervisorName(supervisorName)
                .status(internship.getStatus())
                .startDate(internship.getStartDate())
                .endDate(internship.getEndDate())
                .reportUrl(internship.getReportUrl())
                .supervisorNotes(internship.getSupervisorNotes())
                .createdAt(internship.getCreatedAt())
                .build();
    }
}
