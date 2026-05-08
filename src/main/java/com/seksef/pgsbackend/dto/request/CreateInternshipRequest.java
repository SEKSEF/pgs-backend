package com.seksef.pgsbackend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CreateInternshipRequest {
    @NotNull
    private Long applicationId;

    private Long supervisorId;
    private LocalDate startDate;
    private LocalDate endDate;
}
