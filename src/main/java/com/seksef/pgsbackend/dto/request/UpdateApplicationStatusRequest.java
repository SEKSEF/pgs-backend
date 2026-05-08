package com.seksef.pgsbackend.dto.request;

import com.seksef.pgsbackend.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateApplicationStatusRequest {
    @NotNull
    private ApplicationStatus status;

    private String adminNotes;
}
