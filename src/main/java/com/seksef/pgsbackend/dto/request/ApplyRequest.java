package com.seksef.pgsbackend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApplyRequest {
    @NotNull
    private Long offerId;

    private String coverLetter;
}
