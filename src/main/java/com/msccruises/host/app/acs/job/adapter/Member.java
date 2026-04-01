package com.msccruises.host.app.acs.job.adapter;

import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import org.springframework.lang.Nullable;

import java.time.Instant;
import java.util.UUID;

public interface Member {
    String getId();
    String getUserPrincipalName();
    Integer getEmployeeId();
    Boolean getAccountEnabled();

    @Nullable
    Instant getLastPasswordChangeDateTime();
    UUID getBusinessUnitUUID();
    ProvidersKey getProvidersKey();
}
