package com.seksef.pgsbackend.dto.response;

import com.seksef.pgsbackend.enums.OfferStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class OfferResponse {
    private Long id;
    private String title;
    private String description;
    private String requiredSkills;
    private String domain;
    private String location;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer durationMonths;
    private OfferStatus status;
    private String companyName;
    private Long companyId;
    private LocalDateTime createdAt;
}
