package com.msccruises.host.app.acs.services.resources.dto;

import java.util.Set;
import java.util.UUID;

public class SyncResultDto {
    private Set<UUID> updated;
    private Set<UUID> created;
    private Set<UUID> errors;
}
