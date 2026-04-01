package com.msccruises.host.app.acs.event.services.processor;

import com.msccruises.host.app.acs.entities.ship.Ship;
import com.msccruises.host.app.acs.entities.ship.ShipRepository;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.host.engagement.Engagement;
import com.msccruises.host.app.acs.entities.user.host.engagement.EngagementStatus;
import com.msccruises.host.app.acs.entities.user.host.engagement.FlowReasonChange;
import com.msccruises.host.app.acs.entities.user.host.engagement.FlowReasonCluster;
import com.msccruises.host.app.acs.event.services.contract.SyncProcessor;
import com.msccruises.host.app.acs.event.services.contract.dto.*;
import com.msccruises.host.app.acs.event.services.processor.utils.SyncUtils;
import com.msccruises.host.app.acs.services.engagement.impl.FlowReasonService;
import com.msccruises.host.app.acs.services.monitoring.AcsMonitoringService;
import com.msccruises.host.app.acs.services.organization.OrganizationService;
import com.msccruises.hr.messaging.contract.scheduling.candidate.CandidateEvent;
import com.msccruises.hr.messaging.contract.scheduling.candidate.CandidateEventWrapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.msccruises.host.app.acs.event.services.contract.dto.SyncRequestType.DATA_REMOTION;
import static java.lang.Boolean.TRUE;

@Slf4j
@Component
@AllArgsConstructor
public class CandidateSyncService implements SyncProcessor<User, CandidateEventWrapper> {
    private final OrganizationService organizationService;
    private final ShipRepository shipRepository;
    private final AcsMonitoringService monitoringService;
    private final FlowReasonService flowReasonService;

    private static SyncChange setShip(Engagement engagement, Ship ship, ArrayList<SyncChange> changes) {
        final var shipNameChanges = SyncUtils.compareAndGetMessage(
                "user.engagement.shipName",
                engagement.getShipName(),
                ship.getName());
        if (shipNameChanges != null) {
            changes.add(shipNameChanges);
            engagement.setShipName(ship.getName());
        }

        return shipNameChanges;
    }

    @NonNull
    @Override
    public SyncResult<User> apply(@NonNull SyncRequest<User, CandidateEventWrapper> syncRequest) {
        final var user = syncRequest.entity();
        final var wrapper = syncRequest.event();
        final var event = wrapper.getPayload();

        final var hostUserInfo = user.getHostUserInfo();
        final var engagements = hostUserInfo.getEngagements();

        final var syncType = syncRequest.type();
        final var syncChanges = processEvent(syncType, wrapper.getUiBusinessUnit(), event, user.getId(), engagements);

        return new SyncResult<>(user, syncChanges);
    }

    private List<SyncChange> processEvent(SyncRequestType syncType,
                                          UUID uiBusinessUnit,
                                          CandidateEvent event,
                                          UUID userId,
                                          List<Engagement> engagements) {
        final var engagement = getEngagement(engagements, event.getUiCandidate());
        if (DATA_REMOTION.equals(syncType) || shouldBeDeleted(event))
            return deleteEngagement(userId, engagements, engagement);
        else
            return updateEngagement(uiBusinessUnit, userId, engagement, event);
    }

    private boolean shouldBeDeleted(CandidateEvent event) {
        final var utcDeselectDate = event.getUtcDeselectDate();
        if (utcDeselectDate != null)
            return true;

        final var engagementStatus = EngagementStatus.from(event.getCandidateStatus());
        if (engagementStatus == null)
            return true;

        final var resourceItem = event.getResourceItem();
        return TRUE.equals(resourceItem.getDelete());
    }

    @NonNull
    private List<SyncChange> deleteEngagement(
            @NonNull UUID userId,
            @NonNull List<Engagement> engagements,
            Engagement engagement) {
        if (engagement == null)
            return List.of();

        engagements.remove(engagement);
        monitoringService.deleteMonitoredEngagement(userId, engagement);
        return List.of(new SyncChange("user.engagements[]", Action.DELETE, engagement, null));
    }

    @NonNull
    private List<SyncChange> updateEngagement(
            @NonNull UUID uiBusinessUnit,
            @NonNull UUID userId,
            @NonNull Engagement engagement,
            @NonNull CandidateEvent event) {
        final var changes = new ArrayList<SyncChange>();

        final var newFlowOutReason = event.getEngagement() != null ? event.getEngagement().getUiFlowReasonOut() : null;
        final var flowOutReasonChanges = SyncUtils.compareAndGetMessage(
                "user.engagement[].flowOutReason",
                engagement.getUiFlowOutReason(),
                newFlowOutReason);

        if (flowOutReasonChanges != null) {
            changes.add(flowOutReasonChanges);
            var flowOutReasonChangesList = handleFlowReasonChange(engagement, newFlowOutReason);
            changes.addAll(flowOutReasonChangesList);
        }

        final var resourceItem = event.getResourceItem();
        if (resourceItem == null)
            throw new IllegalArgumentException("resourceItem is null");

        final var resource = resourceItem.getResource();
        if (resource == null)
            throw new IllegalArgumentException("resource is null");

        final var candidateStatus = event.getCandidateStatus();
        final var pkCandidateStatus = candidateStatus.getPkCandidateStatus();
        final var engagementStatus = EngagementStatus.from(pkCandidateStatus);
        if (engagementStatus == null)
            throw new IllegalArgumentException("Unknown engagement status");

        final var uiBusinessUnitChange = SyncUtils.compareAndGetMessage(
                "user.engagement[].uiBusinessUnit",
                engagement.getUiBusinessUnit(),
                uiBusinessUnit);
        if (uiBusinessUnitChange != null) {
            changes.add(uiBusinessUnitChange);
            engagement.setUiBusinessUnit(uiBusinessUnit);
        }

        final var engagementStatusChanges = SyncUtils.compareAndGetMessage(
                "user.engagement[].status",
                engagementStatus,
                resource.getUiSite());
        if (engagementStatusChanges != null) {
            changes.add(engagementStatusChanges);
            engagement.setStatus(engagementStatus);
        }

        final var uiShipChanges = SyncUtils.compareAndGetMessage(
                "user.engagement[].uiShip",
                engagement.getUiShip(),
                resource.getUiSite());
        if (uiShipChanges != null) {
            changes.add(uiShipChanges);
            engagement.setUiShip(resource.getUiSite());
        }

        shipRepository.findById(resource.getUiSite())
                .map(ship -> setShip(engagement, ship, changes))
                .ifPresent(changes::add);

        // Always update checkOut with the new date (for internal logic)
        final var checkOutChanges = SyncUtils.compareAndGetMessage(
                "user.engagement[].checkOut",
                engagement.getCheckOut(),
                resourceItem.getToDate());
        if (checkOutChanges != null) {
            changes.add(checkOutChanges);
            engagement.setCheckOut(resourceItem.getToDate());

            // Update shownCheckOut based on business logic
            updateShownCheckOut(engagement).ifPresent(changes::add);
        }

        final var checkInChanges = SyncUtils.compareAndGetMessage(
                "user.engagement[].checkIn",
                engagement.getCheckIn(),
                resourceItem.getFromDate());
        if (checkInChanges != null) {
            changes.add(checkInChanges);
            engagement.setCheckIn(resourceItem.getFromDate());
        }

        final var hasTravel = EngagementStatus.hasTravelFromStatus(pkCandidateStatus);
        final var hasTravelOut = SyncUtils.compareAndGetMessage(
                "user.engagement[].hasTravelOut",
                engagement.getHasTravelOut(),
                hasTravel);
        if (hasTravelOut != null) {
            changes.add(hasTravelOut);
            engagement.setHasTravelOut(hasTravel);

            // Update shownCheckOut when travel status changes
            updateShownCheckOut(engagement).ifPresent(changes::add);
        }

        final var actualPosition = engagement.getPosition() == null
                ? null
                : engagement.getPosition().getUiJob();
        final var uiPositionHistory = resource.getUiPositionHistory();
        final var positionChanges = SyncUtils.compareAndGetMessage(
                "user.engagement[].position",
                actualPosition,
                uiPositionHistory);
        if (positionChanges != null && tryJobUpdate(uiPositionHistory, engagement))
            changes.add(positionChanges);

        if (!changes.isEmpty())
            monitoringService.monitorEngagement(userId, engagement);

        return changes;
    }

    private List<SyncChange> handleFlowReasonChange(Engagement engagement, UUID newFlowOutReason) {
        final var changes = new ArrayList<SyncChange>();
        if (engagement.getOldFlowOutReason() == null && engagement.getUiFlowOutReason() != null) {
            engagement.setOldFlowOutReason(engagement.getUiFlowOutReason());
            changes.add(new SyncChange("user.engagement[].oldFlowOutReason", Action.UPDATE,
                    null, engagement.getUiFlowOutReason()));
        }

        engagement.setUiFlowOutReason(newFlowOutReason);

        FlowReasonChange changeType = flowReasonService.determineChangeType(
                engagement.getOldFlowOutReason(), newFlowOutReason);

        if (changeType != null) {
            engagement.setFlowReasonChange(changeType);
            changes.add(new SyncChange("user.engagement[].flowReasonChange", Action.UPDATE,
                    null, changeType));
        }

        // Update shownCheckOut when flow reason changes
        updateShownCheckOut(engagement).ifPresent(changes::add);

        return changes;
    }

    private Optional<SyncChange> updateShownCheckOut(Engagement engagement) {
        LocalDate newShownCheckOut = determineShownCheckOut(engagement);

        final var shownCheckOutChanges = SyncUtils.compareAndGetMessage(
                "user.engagement[].shownCheckOut",
                engagement.getShownCheckOut(),
                newShownCheckOut);

        if (shownCheckOutChanges != null) {
            engagement.setShownCheckOut(newShownCheckOut);
            return Optional.of(shownCheckOutChanges);
        }
        return Optional.empty();
    }

    private LocalDate determineShownCheckOut(Engagement engagement) {
        boolean hasTravelOut = engagement.getHasTravelOut() != null && engagement.getHasTravelOut();
        // maybe this is why i should show checkout directly in EngagementMapper for CURRENT engagements with closed travel request
        if (!hasTravelOut) {
            return null;
        }

        FlowReasonChange flowReasonChange = engagement.getFlowReasonChange();
        UUID currentFlowReason = engagement.getUiFlowOutReason();

        if (flowReasonChange == null) {
            FlowReasonCluster currentReasonType = flowReasonService.getFlowReasonType(currentFlowReason);
            boolean currentIsShowable = currentReasonType == FlowReasonCluster.END_OF_CONTRACT;

            return currentIsShowable ? engagement.getCheckOut() : null;
        } else {
            return switch (flowReasonChange) {
                case ALWAYS_END_OF_CONTRACT, DISMISSAL_TO_END_OF_CONTRACT -> engagement.getCheckOut();
                case ALWAYS_DISMISSAL, END_OF_CONTRACT_TO_DISMISSAL -> engagement.getShownCheckOut();
            };
        }
    }

    private boolean tryJobUpdate(UUID uiPositionHistory, Engagement engagement) {
        if (uiPositionHistory == null) return false;

        try {
            final var positionByJob = organizationService.findPositionByJob(uiPositionHistory);
            engagement.setPosition(positionByJob);
            return true;
        } catch (Exception e) {
            log.error("Error while updating job for engagement: {}", engagement.getPelagoKey(), e);
            return false;
        }
    }

    private Engagement getEngagement(@NonNull List<Engagement> engagements,
                                     @NonNull UUID uiCandidate) {
        return engagements
                .stream()
                .filter(e -> uiCandidate.equals(e.getPelagoKey()))
                .findFirst()
                .orElseGet(() -> {
                    final var engagement = new Engagement(uiCandidate);
                    engagements.add(engagement);
                    return engagement;
                });
    }
}