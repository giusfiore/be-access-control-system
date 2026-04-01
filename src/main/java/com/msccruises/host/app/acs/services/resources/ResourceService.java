package com.msccruises.host.app.acs.services.resources;

import com.msccruises.host.app.acs.entities.groups.ResourceGrant;
import com.msccruises.host.app.acs.services.resources.dto.ResourceGroupDto;
import com.msccruises.host.app.acs.services.resources.dto.ResourceTemplateDto;
import com.msccruises.host.app.acs.services.resources.rto.ResourceGroupRto;
import org.springframework.lang.NonNull;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

public interface ResourceService {
    Collection<ResourceGroupDto> getAll();

    Collection<ResourceTemplateDto> getTemplates();

    Collection<ResourceGroupDto> updateResources(@NonNull Collection<ResourceGroupRto> resourceGroupRtos);

    ResourceGroupDto put(@NonNull ResourceGroupRto groupRto);

    Collection<ResourceGroupDto> find(Set<ResourceGrant> resourceGrants);

    void checkGrantsExistence(UUID uiResourceGroup, UUID uiResource, Set<String> grants);
}
