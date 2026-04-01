package com.msccruises.host.app.acs.services.sync;

import java.util.StringJoiner;
import java.util.UUID;

public record SyncFailure(UUID item, String message) {
    @Override
    public String toString() {
        return new StringJoiner("item: " + item)
                .add("message: " + message)
                .toString();
    }
}
