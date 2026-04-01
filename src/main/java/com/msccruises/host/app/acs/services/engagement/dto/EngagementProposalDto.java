package com.msccruises.host.app.acs.services.engagement.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.msccruises.host.app.acs.utils.FormattedInstantSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EngagementProposalDto {
    private UUID uiEngagement;

    @JsonSerialize(using = FormattedInstantSerializer.class)
    private Instant embarkationDate;

    @JsonSerialize(using = FormattedInstantSerializer.class)
    private Instant disembarkationDate;

    private PortInfo signInPort;
    private PortInfo signOutPort;
    private ShipInfo ship;
    private String jobRole;
    private String rank;
    private String status; // PENDING, ACCEPTED, REJECTED

    @JsonSerialize(using = FormattedInstantSerializer.class)
    private Instant proposalDate;

    private Boolean requiresAction;
}