package com.seksef.pgsbackend.service;

import com.seksef.pgsbackend.dto.request.ApplyRequest;
import com.seksef.pgsbackend.dto.request.UpdateApplicationStatusRequest;
import com.seksef.pgsbackend.dto.response.ApplicationResponse;
import com.seksef.pgsbackend.entity.Application;
import com.seksef.pgsbackend.entity.InternshipOffer;
import com.seksef.pgsbackend.entity.StudentProfile;
import com.seksef.pgsbackend.entity.User;
import com.seksef.pgsbackend.enums.OfferStatus;
import com.seksef.pgsbackend.exception.BadRequestException;
import com.seksef.pgsbackend.exception.ResourceNotFoundException;
import com.seksef.pgsbackend.repository.ApplicationRepository;
import com.seksef.pgsbackend.repository.InternshipOfferRepository;
import com.seksef.pgsbackend.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final InternshipOfferRepository offerRepository;

    @Transactional
    public ApplicationResponse apply(ApplyRequest request, User user) {
        StudentProfile student = getStudentProfile(user);
        InternshipOffer offer = offerRepository.findById(request.getOfferId())
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found: " + request.getOfferId()));

        if (offer.getStatus() != OfferStatus.ACTIVE) {
            throw new BadRequestException("This offer is no longer accepting applications");
        }
        if (applicationRepository.existsByStudentAndOffer(student, offer)) {
            throw new BadRequestException("You have already applied to this offer");
        }

        Application application = Application.builder()
                .student(student)
                .offer(offer)
                .coverLetter(request.getCoverLetter())
                .build();
        return toResponse(applicationRepository.save(application));
    }

    public List<ApplicationResponse> getMyApplications(User user) {
        StudentProfile student = getStudentProfile(user);
        return applicationRepository.findByStudent(student)
                .stream().map(this::toResponse).toList();
    }

    public List<ApplicationResponse> getApplicationsForOffer(Long offerId, User user) {
        InternshipOffer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found: " + offerId));
        return applicationRepository.findByOffer(offer)
                .stream().map(this::toResponse).toList();
    }

    public List<ApplicationResponse> getAllApplications() {
        return applicationRepository.findAll()
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public ApplicationResponse updateStatus(Long id, UpdateApplicationStatusRequest request) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found: " + id));
        application.setStatus(request.getStatus());
        application.setAdminNotes(request.getAdminNotes());
        return toResponse(applicationRepository.save(application));
    }

    private StudentProfile getStudentProfile(User user) {
        return studentProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Student profile not found"));
    }

    public ApplicationResponse toResponse(Application app) {
        User student = app.getStudent().getUser();
        return ApplicationResponse.builder()
                .id(app.getId())
                .studentId(app.getStudent().getId())
                .studentName(student.getFirstName() + " " + student.getLastName())
                .studentEmail(student.getEmail())
                .offerId(app.getOffer().getId())
                .offerTitle(app.getOffer().getTitle())
                .companyName(app.getOffer().getCompany().getCompanyName())
                .coverLetter(app.getCoverLetter())
                .status(app.getStatus())
                .adminNotes(app.getAdminNotes())
                .appliedAt(app.getAppliedAt())
                .build();
    }
}
