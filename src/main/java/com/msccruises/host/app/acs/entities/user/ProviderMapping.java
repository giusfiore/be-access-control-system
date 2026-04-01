package com.msccruises.host.app.acs.entities.user;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProviderMapping {
    private UUID uiBusinessUnit;
    private ProvidersKey providerKey;
    private String externalId;
    private String subject;
    private Boolean enabled;
    private Instant lastEntityChange;
    private Instant lastPasswordChange;
    private Instant lastEntityPropagation;
    private Instant lastAppLogin;
    private Instant lastDashboardLogin;
    private Boolean deprecated;

    public Boolean getDeprecated() {
        if(deprecated == null) {
            return false;
        }
        return deprecated;
    }
}
