package com.msccruises.host.app.acs.security.authorization;


import com.msccruises.host.app.acs.entities.groups.OrganizationScope;
import com.msccruises.host.app.acs.entities.org.OrganizationLevel;

import java.util.UUID;

public record AuthorizedGrant(String grant, OrganizationLevel organizationLevel, UUID uiItem) {
    public AuthorizedGrant(String grant, OrganizationScope organizationScope) {
        this(grant, organizationScope.getOrganizationLevel(), organizationScope.getUiItem());
    }
}
