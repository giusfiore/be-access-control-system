package com.msccruises.host.app.acs.security.provider.delegate.resolver.group;

import com.msccruises.host.app.acs.security.authorization.RequestedScope;
import com.msccruises.host.app.resource.server.authentication.ClientType;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import org.springframework.lang.NonNull;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

public interface GroupResolver {
    Collection<GroupInfo> resolve(
            @NonNull UUID uiBusinessUnit,
            @NonNull UUID userId,
            @NonNull UUID requestedResource,
            @NonNull Set<RequestedScope> requestedScopes,
            @NonNull ClientType clientType,
            @NonNull PrincipalType principalType);
}
