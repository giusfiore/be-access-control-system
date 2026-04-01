package com.msccruises.host.app.acs.services.sync;

import java.util.Set;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.stream.Collectors;

public record SyncResult(String action, Set<UUID> itemProcessed, Set<SyncFailure> itemFailed) {
    @Override
    public String toString() {
        return new StringJoiner(action)
                .add(" itemProcessed: " + itemProcessed.stream().map(UUID::toString).collect(Collectors.toSet()))
                .add(" itemFailed: " + itemFailed.stream().map(SyncFailure::toString).collect(Collectors.toSet()))
                .toString();
    }
}
