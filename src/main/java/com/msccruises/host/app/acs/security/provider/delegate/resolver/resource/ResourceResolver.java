package com.msccruises.host.app.acs.security.provider.delegate.resolver.resource;

import org.springframework.lang.Nullable;

import java.net.URI;
import java.util.UUID;

public interface ResourceResolver {
    ResourceKey resolve(URI resource);

    @Nullable
    ResourceInfo resolve(UUID uiResource);
}
