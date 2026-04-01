package com.msccruises.host.app.acs.event.services.contract.dto;

import org.springframework.lang.NonNull;

import java.util.UUID;

public record SyncRequest<T, R>(@NonNull UUID uiBusinessUnit,
                                @NonNull SyncRequestType type,
                                @NonNull T entity,
                                @NonNull R event) {

    public SyncRequest(@NonNull SyncRequest<T, R> old, @NonNull T entity) {
        this(old.uiBusinessUnit(), old.type(), entity, old.event());
    }
}
