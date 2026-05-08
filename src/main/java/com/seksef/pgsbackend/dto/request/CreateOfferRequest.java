package com.seksef.pgsbackend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateOfferRequest {
    @NotBlank
    private String title;

    @NotBlank
    private String description;

    private String requiredSkills;
    private String domain;
    private String location;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;

    private Integer durationMonths;
}
