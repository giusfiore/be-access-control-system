package com.msccruises.host.app.acs.event.services.contract.dto;

import com.msccruises.hr.messaging.contract.EventTypes;

public enum SyncRequestType {
    DATA_SYNC,
    DATA_UPDATE,
    DATA_REMOTION;

    public static SyncRequestType fromEventType(EventTypes eventType) {
        return switch (eventType) {
            case CREATION, UPDATE, RESTORATION, SYNC -> DATA_UPDATE;
            case DELETION, ARCHIVAL -> DATA_REMOTION;
        };
    }
}
