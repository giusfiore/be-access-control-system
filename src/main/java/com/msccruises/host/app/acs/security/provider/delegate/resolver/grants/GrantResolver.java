package com.msccruises.host.app.acs.security.provider.delegate.resolver.grants;

import com.msccruises.host.app.acs.security.authorization.AuthorizedGrant;
import com.msccruises.host.app.acs.security.authorization.RequestedScope;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.group.GroupInfo;
import org.springframework.lang.NonNull;

import java.util.Collection;
import java.util.Set;

public interface GrantResolver {
    Set<AuthorizedGrant> resolve(@NonNull Collection<GroupInfo> groupInfo,
                                 @NonNull Set<RequestedScope> requestedScopes,
                                 @NonNull String resourceKey);
}
