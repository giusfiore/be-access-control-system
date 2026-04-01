package com.msccruises.host.app.acs.event.consumer;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.event.services.contract.SyncProcessor;
import com.msccruises.host.app.acs.event.services.contract.SyncRepository;
import com.msccruises.hr.messaging.contract.accounting.CrewContractEvent;
import com.msccruises.hr.messaging.contract.accounting.CrewContractEventWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Supplier;

@Slf4j
@Component
public class CrewContractConsumer extends AbstractSyncEventConsumer<CrewContractEventWrapper, CrewContractEvent, User> {

    public CrewContractConsumer(SyncRepository<User> syncRepository,
                                       SyncProcessor<User, CrewContractEventWrapper> syncProcessor) {
        super(syncRepository, syncProcessor);
    }

    @Override
    public boolean interested(CrewContractEventWrapper eventPayload) {
        if (eventPayload.getPayload() == null) {
            log.info("Payload is null");
            return false;
        }

        if (eventPayload.getPayload().getUiCandidate() == null) {
            log.info("UiCandidate is null");
            return false;
        }

        if (eventPayload.getPayload().getUiEmployee() == null) {
            log.info("UiEmployee is null");
            return false;
        }

        return true;
    }

    @Override
    protected UUID extractSyncId(CrewContractEventWrapper eventPayload) {
        return eventPayload.getPayload().getUiEmployee();
    }

    @Override
    protected Supplier<User> missingEntitySupplier(CrewContractEventWrapper eventPayload) {
        return () -> {
            log.info("No user found for UiCandidate: {}", eventPayload.getPayload().getUiCandidate());
            return null;
        };
    }
}