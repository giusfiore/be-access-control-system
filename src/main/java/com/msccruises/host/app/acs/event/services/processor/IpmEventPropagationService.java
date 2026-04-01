package com.msccruises.host.app.acs.event.services.processor;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.event.services.contract.SyncProcessor;
import com.msccruises.host.app.acs.event.services.contract.dto.Action;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncChange;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncRequest;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncResult;
import com.msccruises.hr.messaging.contract.ipm.IpmEventWrapper;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class IpmEventPropagationService implements SyncProcessor<User, IpmEventWrapper> {
    private final UserRepository userRepository;

    @Override
    public SyncResult<User> apply(SyncRequest<User, IpmEventWrapper> syncRequest) {
        UUID uiEmployee = syncRequest.event().getPayload().getUiEmployee();
        UUID uiCandidate = syncRequest.event().getPayload().getUiCandidate();
        UUID uiIpm = syncRequest.event().getPayload().getUiIpm();
        final var userOptional = userRepository.findBySyncId(uiEmployee);

        if (userOptional.isEmpty()) {
            throw new IllegalArgumentException("User with uiEmployee " + uiEmployee + " not found.");
        }

        final var user = userOptional.get();
        final var hostUserInfo = user.getHostUserInfo();

        if (hostUserInfo == null) {
            throw new IllegalStateException("HostUserInfo is missing for user with uiEmployee " + uiEmployee);
        }

        // Find the engagement with the matching pelagoKey
        final var engagements = hostUserInfo.getEngagements();
        final var engagement = engagements.stream()
                .filter(e -> uiCandidate.equals(e.getPelagoKey()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Engagement with pelagoKey " + uiCandidate + " not found."));

        // Update the uiIpm field
        engagement.setUiIpm(uiIpm);

        // Save the updated user
        return new SyncResult<>(userRepository.save(user),
                List.of(new SyncChange("uiIpm", Action.ADD, null, uiIpm.toString())));
    }
}