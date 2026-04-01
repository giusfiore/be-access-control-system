package com.msccruises.host.app.acs.event.consumer;

import com.msccruises.host.app.acs.event.services.contract.SyncProcessor;
import com.msccruises.host.app.acs.event.services.contract.SyncRepository;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncRequest;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncRequestType;
import com.msccruises.hr.messaging.contract.PayloadWrapper;
import com.msccruises.hr.messaging.engine.processor.EventConsumer;
import com.msccruises.hr.messaging.engine.processor.EventInterestChecker;
import lombok.extern.slf4j.Slf4j;

import java.util.UUID;
import java.util.function.Supplier;

import static com.msccruises.host.app.acs.event.services.processor.utils.SyncUtils.getSyncChangesMessage;

@Slf4j
public abstract class AbstractSyncEventConsumer<T extends PayloadWrapper<R>, R, E>
        implements EventConsumer<T, R>, EventInterestChecker<T, R> {
    private final SyncRepository<E> syncRepository;
    private final SyncProcessor<E, T> syncProcessor;

    public AbstractSyncEventConsumer(SyncRepository<E> syncRepository, SyncProcessor<E, T> syncProcessor) {
        this.syncRepository = syncRepository;
        this.syncProcessor = syncProcessor;
    }

    protected abstract Supplier<E> missingEntitySupplier(T eventPayload);

    /**
     * Extracts the syncId from the event payload
     *
     * @param eventPayload the event payload
     * @return the id of the ENTITY that is being updated
     */
    protected abstract UUID extractSyncId(T eventPayload);

    @Override
    public void accept(T eventPayload) {
        final var syncId = extractSyncId(eventPayload);
        final var uiBusinessUnit = eventPayload.getUiBusinessUnit();
        final var eventType = eventPayload.getEventType();

        final var entity = syncRepository
                .findBySyncId(syncId)
                .orElseGet(missingEntitySupplier(eventPayload));

        if (entity == null) {
            log.info("Entity, with syncId: {} not found and not necessary", syncId);
            return;
        }

        final var syncRequestType = SyncRequestType.fromEventType(eventType);
        final var syncRequest = new SyncRequest<>(uiBusinessUnit, syncRequestType, entity, eventPayload);
        final var syncResult = syncProcessor.apply(syncRequest);

        final var changes = syncResult.getChanges();
        if (changes.isEmpty())
            return;

        final var updatedEntity = syncResult.getEntity();
        syncRepository.save(updatedEntity);

        log.info("User with SyncId: {} updated: {}", syncId, getSyncChangesMessage(changes));
    }
}
