package com.msccruises.host.app.acs.security.provider.delegate.resolver.scope;

import com.msccruises.host.app.acs.entities.scope.Scope;
import com.msccruises.host.app.acs.entities.scope.ScopeRepository;
import com.msccruises.host.app.acs.entities.scope.ScopeType;
import com.msccruises.host.app.acs.security.authorization.RequestedScope;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.security.access.AuthorizationServiceException;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
@org.springframework.context.annotation.Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class DefaultScopeResolver implements ScopeResolver {
    private final ConcurrentHashMap<UUID, Map<UUID, ScopeInfo>> scopesMap;
    private final ConcurrentHashMap<UUID, UUID> ashoreScopes;
    private final ConcurrentHashMap<UUID, UUID> overallScopes;

    public DefaultScopeResolver(ScopeRepository repository) {
        this.scopesMap = new ConcurrentHashMap<>();
        this.ashoreScopes = new ConcurrentHashMap<>();
        this.overallScopes = new ConcurrentHashMap<>();

        for (Scope scope : repository.findAll()) {
            final var uiBusinessUnit = scope.getUiBusinessUnit();
            scopesMap
                    .computeIfAbsent(uiBusinessUnit, k -> new HashMap<>())
                    .put(scope.getId(), ScopeInfo.fromScope(scope));

            if (ScopeType.ASHORE.equals(scope.getType()))
                ashoreScopes.put(uiBusinessUnit, scope.getId());

            if (ScopeType.ALL.equals(scope.getType()))
                overallScopes.put(uiBusinessUnit, scope.getId());
        }
    }

    @NonNull
    @Override
    public Set<RequestedScope> resolve(UUID uiBusinessUnit, Set<UUID> uiScopes, UUID optionalSelfShip) {
        final var businessUnitGrants = scopesMap.get(uiBusinessUnit);
        if (businessUnitGrants == null)
            throw new AuthorizationServiceException("Business unit unknown");

        final var requestedScopes = new HashSet<RequestedScope>();

        for (final var uiScope : uiScopes) {
            final var grantedScope = businessUnitGrants.get(uiScope);
            if (grantedScope == null)
                throw new AuthorizationServiceException("Scope unknown");

            final var requestedScope = grantedScope.asRequestedScope(optionalSelfShip);
            requestedScopes.add(requestedScope);
        }

        return requestedScopes;
    }

    @NonNull
    @Override
    public Set<RequestedScope> getAllScope(UUID uiBusinessUnit) {
        final var businessUnitGrants = scopesMap.get(uiBusinessUnit);
        if (businessUnitGrants == null)
            throw new AuthorizationServiceException("Business unit unknown");

        return businessUnitGrants
                .values()
                .stream()
                .map(ScopeInfo::asRequestedScope)
                .collect(Collectors.toSet());
    }

    @NonNull
    @Override
    public UUID getAshoreScope(UUID uiBusinessUnit) {
        final var ashoreScope = ashoreScopes.get(uiBusinessUnit);
        if (ashoreScope == null)
            throw new AuthorizationServiceException("Ashore scope unknown");

        return ashoreScope;
    }

    @NonNull
    @Override
    public UUID getOverallScope(UUID uiBusinessUnit) {
        final var overallScope = overallScopes.get(uiBusinessUnit);
        if (overallScope == null)
            throw new AuthorizationServiceException("Overall scope unknown");

        return overallScope;
    }

    private record ScopeInfo(String name, UUID uiScope, UUID uiImage, ScopeType type) {
        public static ScopeInfo fromScope(Scope scope) {
            return new ScopeInfo(scope.getName(), scope.getId(), scope.getUiImage(), scope.getType());
        }

        public RequestedScope asRequestedScope() {
            return asRequestedScope(null);
        }

        public RequestedScope asRequestedScope(@Nullable UUID uiSelfShip) {
            return new RequestedScope(
                    name(),
                    uiScope(),
                    type(),
                    uiImage(),
                    uiScope().equals(uiSelfShip));
        }
    }
}
