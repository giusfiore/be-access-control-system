package com.msccruises.host.app.acs.security.provider.delegate.resolver.scope;

import com.msccruises.host.app.acs.security.authorization.RequestedScope;
import org.springframework.lang.NonNull;

import java.util.Set;
import java.util.UUID;

public interface ScopeResolver {
    @NonNull
    Set<RequestedScope> resolve(UUID uiBusinessUnit, Set<UUID> uiScopes, UUID optionalSelfShip);

    @NonNull
    UUID getAshoreScope(UUID uiBusinessUnit);

    @NonNull
    UUID getOverallScope(UUID uiBusinessUnit);

    @NonNull
    Set<RequestedScope> getAllScope(UUID uiBusinessUnit);
}
