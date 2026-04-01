package com.msccruises.host.app.acs.services.engagement.dto;

import com.msccruises.host.app.acs.services.engagement.rto.ProposalResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EngagementProposalResponseDto {
    private UUID uiEngagement;
    private ProposalResponse action;
    private String message;
    private String messageCode;
    private String level; // warn, error, info
}