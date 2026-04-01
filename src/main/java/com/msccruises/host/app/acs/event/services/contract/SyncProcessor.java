package com.msccruises.host.app.acs.event.services.contract;

import com.msccruises.host.app.acs.event.services.contract.dto.SyncRequest;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncResult;
import org.springframework.lang.NonNull;

public interface SyncProcessor<E, V> {
    /**
     * Apply the processor to the given sync request.
     * <p>
     * <b>Note:</b> This method can have side effects on the entity!
     * </p>
     *
     * @param syncRequest the entity sync request
     * @return SyncResult that contains the entity and a collection representing the ganges on the entity
     */
    @NonNull
    SyncResult<E> apply(@NonNull SyncRequest<E, V> syncRequest);
}
