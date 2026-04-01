package com.msccruises.host.app.acs.config.client.pelago.scheduling.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EngagementProposalInfoDto {
    private UUID uiEmployee;
    private UUID uiCandidates;
    private UUID uiResourceItem;
    private UUID uiCrewContract;
    private UUID uiHRStatus;
}