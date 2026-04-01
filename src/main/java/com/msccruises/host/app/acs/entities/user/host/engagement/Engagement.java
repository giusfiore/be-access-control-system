package com.msccruises.host.app.acs.entities.user.host.engagement;

import com.msccruises.host.app.acs.entities.user.host.Position;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Engagement {
    private UUID uiBusinessUnit;

    private UUID pelagoKey;

    private UUID uiShip;

    private UUID uiIpm;

    private String shipName;

    private LocalDate checkOut;

    private LocalDate checkIn;

    private Position position;

    private Boolean hasTravelOut;

    private EngagementStatus status;

    private UUID contractUiFile;

    private ContractStatus contractStatus;

    private UUID disembarkationLetterUiFile;

    private UUID uiRank;

    private String rankDescription;

    private UUID  uiFlowOutReason;

    private UUID oldFlowOutReason;

    private FlowReasonChange flowReasonChange;

    private LocalDate shownCheckOut;

    public Engagement(UUID pelagoKey) {
        this.pelagoKey = pelagoKey;
    }
}