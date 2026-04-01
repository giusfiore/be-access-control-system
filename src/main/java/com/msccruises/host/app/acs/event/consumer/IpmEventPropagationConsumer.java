package com.msccruises.host.app.acs.event.consumer;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.event.services.contract.SyncProcessor;
import com.msccruises.host.app.acs.event.services.contract.SyncRepository;
import com.msccruises.hr.messaging.contract.ipm.IpmEvent;
import com.msccruises.hr.messaging.contract.ipm.IpmEventWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Supplier;

@Slf4j
@Component
public class IpmEventPropagationConsumer extends AbstractSyncEventConsumer<IpmEventWrapper, IpmEvent, User> {

    public IpmEventPropagationConsumer(SyncRepository<User> syncRepository,
                                       SyncProcessor<User, IpmEventWrapper> syncProcessor) {
        super(syncRepository, syncProcessor);
    }

    @Override
    public boolean interested(IpmEventWrapper eventPayload) {
        if (eventPayload.getPayload() == null) {
            log.info("Payload is null");
            return false;
        }

        if (eventPayload.getPayload().getUiIpm() == null) {
            log.info("uiIpm is null");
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
    protected UUID extractSyncId(IpmEventWrapper eventPayload) {
        return eventPayload.getPayload().getUiEmployee();
    }

    @Override
    protected Supplier<User> missingEntitySupplier(IpmEventWrapper eventPayload) {
        return () -> {
            log.info("No user found for UiCandidate: {}", eventPayload.getPayload().getUiCandidate());
            return null;
        };
    }
}