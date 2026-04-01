package com.msccruises.host.app.acs.services.sync.engagement.repositories.entities;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class PelagoEngagement {
    private UUID uiEmployee;
    private UUID pelagoKey;
    private Integer pkCandidateStatus;
    private UUID uiShip;
    private UUID uiBusinessUnit;
    private String shipName;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private UUID uiJob;
    private UUID uiIpm;
    private UUID unsignedContract;
    private UUID agencySignedContract;
    private UUID crewSignedContract;
    private UUID uiRank;
    private String rankDescription;
    private UUID uiFlowOutReason;
    private Boolean isFlowOutReasonChangeDismissal;
}