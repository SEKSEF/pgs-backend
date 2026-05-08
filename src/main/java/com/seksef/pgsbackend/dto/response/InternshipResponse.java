package com.seksef.pgsbackend.dto.response;

import com.seksef.pgsbackend.enums.InternshipStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class InternshipResponse {
    private Long id;
    private Long applicationId;
    private String studentName;
    private String studentEmail;
    private String offerTitle;
    private String companyName;
    private String supervisorName;
    private InternshipStatus status;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reportUrl;
    private String supervisorNotes;
    private LocalDateTime createdAt;
}
