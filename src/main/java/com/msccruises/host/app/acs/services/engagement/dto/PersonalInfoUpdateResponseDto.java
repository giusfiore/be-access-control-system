package com.msccruises.host.app.acs.services.engagement.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.msccruises.host.app.acs.utils.FormattedInstantSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonalInfoUpdateResponseDto {
    private UUID stagingId;
    private String status; // PENDING, APPROVED, REJECTED
    private Boolean requiresApproval;
    private String message;
    private String nextStep; // DOCUMENTS, HOMEPAGE
    @JsonSerialize(using = FormattedInstantSerializer.class)
    private Instant submittedAt;
    @JsonSerialize(using = FormattedInstantSerializer.class)
    private Instant processedAt;
}