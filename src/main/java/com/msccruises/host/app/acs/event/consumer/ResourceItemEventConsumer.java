package com.msccruises.host.app.acs.event.consumer;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.event.services.contract.SyncProcessor;
import com.msccruises.host.app.acs.event.services.contract.SyncRepository;
import com.msccruises.hr.messaging.contract.scheduling.resource.ResourceItemEvent;
import com.msccruises.hr.messaging.contract.scheduling.resource.ResourceItemEventWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Supplier;

@Slf4j
@Component
public class ResourceItemEventConsumer extends AbstractSyncEventConsumer<ResourceItemEventWrapper, ResourceItemEvent, User> {
    public ResourceItemEventConsumer(SyncRepository<User> syncRepository,
                                     SyncProcessor<User, ResourceItemEventWrapper> syncProcessor) {
        super(syncRepository, syncProcessor);
    }

    @Override
    public boolean interested(ResourceItemEventWrapper eventPayload) {
        if (eventPayload == null)
            return false;

        if (eventPayload.getPayload() == null) {
            log.info("Payload is null");
            return false;
        }

        if (eventPayload.getPayload().getResourceItemEventType() == null) {
            log.info("ResourceItemEventType is null");
            return false;
        }

        if (eventPayload.getUiBusinessUnit() == null) {
            log.info("UiBusinessUnit is null");
            return false;
        }

        if (eventPayload.getPayload().getResource() == null
                || eventPayload.getPayload().getResource().getUiSite() == null) {
            log.info("Resource or UiSite is null");
            return false;
        }

        final var uiCandidate = eventPayload.getPayload().getUiSelectedCandidate();
        if (uiCandidate == null) {
            log.info("UiSelectedCandidate is null");
            return false;
        }

        final var uiEmployee = eventPayload.getPayload().getUiSelectedEmployee();
        if (uiEmployee == null) {
            log.info("UiSelectedEmployee is null");
            return false;
        }

        return true;
    }

    @Override
    protected UUID extractSyncId(ResourceItemEventWrapper eventPayload) {
        return eventPayload.getPayload().getUiSelectedEmployee();
    }

    @Override
    protected Supplier<User> missingEntitySupplier(ResourceItemEventWrapper eventPayload) {
        return () -> null;
    }
}
