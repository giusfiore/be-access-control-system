package com.msccruises.host.app.acs.services.engagement.rto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EngagementProposalResponseRto {
    private ProposalResponse action;
    private Integer pkRejectionReason;
    @Size(max = 300)
    private String notes;
}