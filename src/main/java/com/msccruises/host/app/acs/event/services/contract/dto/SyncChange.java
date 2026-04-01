package com.msccruises.host.app.acs.event.services.contract.dto;

public record SyncChange(String field, Action action, Object oldValue, Object newValue) {
    public SyncChange {
        if (field == null) {
            throw new IllegalArgumentException("field cannot be null");
        }
    }
}
