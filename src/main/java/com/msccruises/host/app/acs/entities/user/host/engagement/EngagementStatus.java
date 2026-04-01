package com.msccruises.host.app.acs.entities.user.host.engagement;

import com.msccruises.hr.messaging.contract.scheduling.candidate.CandidateEvent;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public enum EngagementStatus {
    PROPOSAL,
    ACCEPTED,
    ONBOARD,
    ENDED;

    public static boolean hasTravelFromStatus(Integer fkCandidateStatusHasTravel) {
        return List.of(7, 8, 9).contains(fkCandidateStatusHasTravel);
    }

    public static EngagementStatus from(CandidateEvent.CandidateStatus candidateStatus) {
        if (candidateStatus == null)
            return null;
        else
            return from(candidateStatus.getPkCandidateStatus());
    }

    public static EngagementStatus from(Integer status) {
        if (status == null)
            return null;
        return switch (status) {
            case 3 -> PROPOSAL;
            case 4, 5 -> ACCEPTED;
            case 6, 7 -> ONBOARD;
            case 8 -> ENDED;
            default -> null;
        };
    }
}
