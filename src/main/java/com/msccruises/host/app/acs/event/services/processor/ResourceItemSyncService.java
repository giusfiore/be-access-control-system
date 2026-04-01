package com.msccruises.host.app.acs.event.services.processor;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.host.engagement.Engagement;
import com.msccruises.host.app.acs.event.services.contract.SyncProcessor;
import com.msccruises.host.app.acs.event.services.contract.dto.Action;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncChange;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncRequest;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncResult;
import com.msccruises.host.app.acs.event.services.processor.utils.SyncUtils;
import com.msccruises.host.app.acs.services.monitoring.AcsMonitoringService;
import com.msccruises.host.app.acs.services.sync.engagement.EngagementSyncService;
import com.msccruises.hr.messaging.contract.scheduling.resource.ResourceItemEvent;
import com.msccruises.hr.messaging.contract.scheduling.resource.ResourceItemEventWrapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@AllArgsConstructor
public class ResourceItemSyncService implements SyncProcessor<User, ResourceItemEventWrapper> {
    private final EngagementSyncService engagementSyncService;
    private final AcsMonitoringService acsMonitoringService;

    @NonNull
    @Override
    public SyncResult<User> apply(@NonNull SyncRequest<User, ResourceItemEventWrapper> syncRequest) {
        final var user = syncRequest.entity();
        final var event = syncRequest.event().getPayload();

        final var uiCandidate = event.getUiSelectedCandidate();
        if (uiCandidate == null)
            throw new IllegalArgumentException("UiCandidate is null");

        final var checkedUser = checkEngagement(user, event.getUiSelectedCandidate());
        final var hostUserInfo = user.getHostUserInfo();
        final var engagements = hostUserInfo.getEngagements();

        final List<SyncChange> changes;
        if (event.getDelete())
            changes = handleDeletion(user.getId(), event, engagements);
        else
            changes = checkForDateChange(event, engagements);

        return new SyncResult<>(checkedUser, changes);
    }

    private List<SyncChange> checkForDateChange(ResourceItemEvent event, List<Engagement> engagements) {
        final var uiCandidate = event.getUiSelectedCandidate();
        final var engagement = getEngagement(engagements, uiCandidate);
        if (engagement == null)
            return List.of();

        return processDateChange(engagement, event);
    }

    private List<SyncChange> handleDeletion(UUID userId,
                                            ResourceItemEvent event,
                                            List<Engagement> engagements) {
        final var uiCandidate = event.getUiSelectedCandidate();
        final var engagement = getEngagement(engagements, uiCandidate);
        if (engagement == null)
            return List.of();

        engagements.remove(engagement);
        acsMonitoringService.deleteMonitoredEngagement(userId, engagement);

        return List.of(new SyncChange("user.engagements[]", Action.DELETE, engagement, null));
    }

    private User checkEngagement(User user, UUID uiCandidate) {
        final var isPresent = user
                .getHostUserInfo()
                .getEngagements()
                .stream()
                .anyMatch(e -> uiCandidate.equals(e.getPelagoKey()));

        if (isPresent)
            return user;

        log.warn("ENGAGEMENT -> a resource item date change retrieved without candidate");
        return engagementSyncService.syncEngagement(user);
    }

    @NonNull
    private List<SyncChange> processDateChange(
            @NonNull Engagement engagement,
            @NonNull ResourceItemEvent event) {
        final var changes = new ArrayList<SyncChange>();

        final var checkOutChanges = SyncUtils.compareAndGetMessage(
                "user.engagement[].checkOut",
                engagement.getCheckOut(),
                event.getToDate());
        if (checkOutChanges != null) {
            changes.add(checkOutChanges);
            engagement.setCheckOut(event.getToDate());
        }

        final var checkInChanges = SyncUtils.compareAndGetMessage(
                "user.engagement[].checkIn",
                engagement.getCheckIn(),
                event.getFromDate());
        if (checkInChanges != null) {
            changes.add(checkInChanges);
            engagement.setCheckIn(event.getFromDate());
        }

        return changes;
    }

    private Engagement getEngagement(@NonNull List<Engagement> engagements,
                                     @NonNull UUID uiCandidate) {
        return engagements
                .stream()
                .filter(e -> uiCandidate.equals(e.getPelagoKey()))
                .findFirst()
                .orElse(null);
    }

}
