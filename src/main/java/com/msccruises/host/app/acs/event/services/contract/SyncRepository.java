package com.msccruises.host.app.acs.event.services.contract;

import java.util.Optional;
import java.util.UUID;

public interface SyncRepository<T> {
    Optional<T> findBySyncId(UUID syncId);

    T save(T entity);
}
