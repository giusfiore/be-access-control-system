package com.msccruises.host.app.acs.security.provider.delegate;

import com.msccruises.host.app.acs.security.authorization.UserAuthorization;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.client.ExternalAuthenticationInfo;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.resource.ResourceKey;
import org.springframework.lang.NonNull;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Set;
import java.util.UUID;

public interface DelegateAuthorizationProvider {
    boolean support(@NonNull UUID uiBusinessUnit);

    @NonNull
    UserAuthorization authorize(@NonNull Jwt subjectToken,
                                @NonNull ExternalAuthenticationInfo externalAuthenticationInfo,
                                @NonNull Set<UUID> scopes,
                                @NonNull String neededAudience,
                                @NonNull ResourceKey requestedResource);
}
