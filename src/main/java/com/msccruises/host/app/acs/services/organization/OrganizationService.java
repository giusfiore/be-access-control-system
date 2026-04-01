package com.msccruises.host.app.acs.services.organization;

import com.msccruises.host.app.acs.entities.org.OrganizationLevel;
import com.msccruises.host.app.acs.entities.user.host.Position;
import com.msccruises.host.app.acs.services.groups.dto.OrganizationScopeDto;
import com.msccruises.host.app.acs.services.organization.dto.OrganizationDto;
import org.springframework.lang.NonNull;

import java.util.Collection;
import java.util.UUID;

public interface OrganizationService {
    Collection<OrganizationDto> findAllDto(@NonNull UUID uiBusinessUnit);

    OrganizationScopeDto findOrgScopeOrThrow(OrganizationLevel organizationLevel, UUID uiItem);

    Position findPositionByJob(UUID uiJob);
}
