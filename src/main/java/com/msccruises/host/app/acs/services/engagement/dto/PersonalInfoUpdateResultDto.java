package com.msccruises.host.app.acs.services.engagement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PersonalInfoUpdateResultDto {
    private String message;
    private Boolean requiresApproval;
    private String nextStep;
}