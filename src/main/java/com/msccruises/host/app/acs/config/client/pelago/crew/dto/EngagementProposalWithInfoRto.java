package com.msccruises.host.app.acs.config.client.pelago.crew.dto;

import com.msccruises.host.app.acs.services.engagement.rto.ProposalResponse;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EngagementProposalWithInfoRto {
    private ProposalResponse condition;
    private Integer reason;
    @Size(max = 300)
    private String notes;
    
    // Additional scheduling info required for rejection
    private UUID uiEmployee;
    private UUID uiCandidates;
    private UUID uiResourceItem;
    private UUID uiCrewContract;
    private UUID uiHRStatus;
    private UUID uiEngagement;
    private Boolean isSelf;
}