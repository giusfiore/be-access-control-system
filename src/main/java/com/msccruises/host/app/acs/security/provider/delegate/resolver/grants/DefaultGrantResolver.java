package com.msccruises.host.app.acs.security.provider.delegate.resolver.grants;

import com.msccruises.host.app.acs.entities.groups.OrganizationScope;
import com.msccruises.host.app.acs.security.authorization.AuthorizedGrant;
import com.msccruises.host.app.acs.security.authorization.RequestedScope;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.group.GroupInfo;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.access.AuthorizationServiceException;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@org.springframework.context.annotation.Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class DefaultGrantResolver implements GrantResolver {
    @Override
    public Set<AuthorizedGrant> resolve(@NonNull Collection<GroupInfo> groupInfo,
                                        @NonNull Set<RequestedScope> requestedScopes,
                                        @NonNull String resourceKey) {
        final var checker = new HashMap<String, GrantChecker>();

        for (GroupInfo info : groupInfo) {
            for (String grant : info.grants()) {
                checker.computeIfAbsent(
                                grant,
                                grantKey -> new GrantChecker(resourceKey, grantKey, requestedScopes))
                        .add(info.organizationScope())
                        .add(info.scopes());
            }
        }

        return checker
                .values()
                .stream()
                .map(GrantChecker::computeGrants)
                .collect(Collectors.toSet());
    }

    private static class GrantChecker {
        private final String resourceKey;
        private final String grant;
        private final Map<UUID, Boolean> scopeGrant;
        private OrganizationScope organizationScope;

        public GrantChecker(String resourceKey,
                            String grant,
                            Set<RequestedScope> requestedScopes) {
            this.resourceKey = resourceKey;
            this.grant = grant;
            this.scopeGrant = requestedScopes
                    .stream()
                    .map(RequestedScope::uiScope)
                    .map(scope -> Map.entry(scope, false))
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
        }

        public GrantChecker add(OrganizationScope organizationScope) {
            if (this.organizationScope == null) {
                this.organizationScope = organizationScope;
                return this;
            }

            this.organizationScope = organizationScope;
            return this;
        }

        public void add(Set<UUID> scopes) {
            for (UUID scope : scopes)
                scopeGrant.replace(scope, true);
        }

        public AuthorizedGrant computeGrants() {
            var isValid = scopeGrant
                    .values()
                    .stream()
                    .allMatch(Boolean.TRUE::equals);

            if (!isValid)
                throw new AuthorizationServiceException("Invalid grant");

            if (organizationScope == null)
                throw new AuthorizationServiceException("Invalid organization level");

            return new AuthorizedGrant(
                    resourceKey + "_" + grant,
                    organizationScope);
        }
    }
}
