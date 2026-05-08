package com.seksef.pgsbackend.dto.response;

import com.seksef.pgsbackend.enums.ApplicationStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ApplicationResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private Long offerId;
    private String offerTitle;
    private String companyName;
    private String coverLetter;
    private ApplicationStatus status;
    private String adminNotes;
    private LocalDateTime appliedAt;
}
