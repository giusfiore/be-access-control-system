package com.msccruises.host.app.acs.security.provider.delegate.resolver.group;

import com.msccruises.host.app.acs.entities.groups.OrganizationScope;

import java.util.Set;
import java.util.UUID;

public record GroupInfo(OrganizationScope organizationScope,
                        Set<UUID> scopes,
                        Set<String> grants) {
}
