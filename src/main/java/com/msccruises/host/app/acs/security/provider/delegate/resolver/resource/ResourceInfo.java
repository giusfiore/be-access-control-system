package com.msccruises.host.app.acs.security.provider.delegate.resolver.resource;

import com.msccruises.host.app.acs.entities.resource.ResourceType;

import java.util.UUID;

public record ResourceInfo(UUID uiResourceGroup,
                           String resourceGroupName,
                           UUID uiResource,
                           String resourceName,
                           ResourceType type) {
}
