package com.msccruises.host.app.acs.event.consumer;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.event.services.contract.SyncProcessor;
import com.msccruises.host.app.acs.event.services.contract.SyncRepository;
import com.msccruises.hr.messaging.contract.scheduling.candidate.CandidateEvent;
import com.msccruises.hr.messaging.contract.scheduling.candidate.CandidateEventWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Supplier;

@Slf4j
@Component
public class CandidateEventConsumer extends AbstractSyncEventConsumer<CandidateEventWrapper, CandidateEvent, User> {

    public CandidateEventConsumer(SyncRepository<User> syncRepository,
                                  SyncProcessor<User, CandidateEventWrapper> syncProcessor) {
        super(syncRepository, syncProcessor);
    }

    @Override
    public boolean interested(CandidateEventWrapper eventPayload) {
        final var payload = eventPayload.getPayload();
        if (payload == null) {
            log.info("Payload is null");
            return false;
        }

        final var candidateEventType = payload.getCandidateEventType();
        if (candidateEventType == null) {
            log.info("CandidateEventType is null");
            return false;
        }

        final var candidateStatus = payload.getCandidateStatus();
        if (candidateStatus == null) {
            log.info("CandidateStatus is null");
            return false;
        }

        final var pkCandidateStatus = candidateStatus.getPkCandidateStatus();
        if (pkCandidateStatus == null) {
            log.info("PkCandidateStatus is null");
            return false;
        } else if (pkCandidateStatus == 2) {
            log.info("PkCandidateStatus is in pre-scheduled, not interested");
            return false;
        }

        if (payload.getUiEmployee() == null) {
            log.info("UiEmployee is null");
            return false;
        }

        final var engagement = payload.getEngagement();
        if (engagement == null) {
            log.info("Engagement is null");
            return false;
        }

        if (eventPayload.getUiBusinessUnit() == null) {
            log.info("UiBusinessUnit is null");
            return false;
        }

        if (payload.getResourceItem() == null
                || payload.getResourceItem().getResource() == null
                || payload.getResourceItem().getResource().getUiSite() == null) {
            log.info("ResourceItem or Resource or UiSite is null");
            return false;
        }

        return true;
    }

    @Override
    protected UUID extractSyncId(CandidateEventWrapper eventPayload) {
        return eventPayload.getPayload().getUiEmployee();
    }

    @Override
    protected Supplier<User> missingEntitySupplier(CandidateEventWrapper eventPayload) {
        return () -> null;
    }
}
