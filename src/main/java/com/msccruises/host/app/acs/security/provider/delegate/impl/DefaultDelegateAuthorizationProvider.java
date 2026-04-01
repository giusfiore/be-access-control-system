package com.msccruises.host.app.acs.security.provider.delegate.impl;

import com.msccruises.host.app.acs.config.client.pelago.crew.CrewProxy;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.security.authorization.RequestedScope;
import com.msccruises.host.app.acs.security.authorization.SecurityUserInfo;
import com.msccruises.host.app.acs.security.authorization.UserAuthorization;
import com.msccruises.host.app.acs.security.provider.delegate.DelegateAuthorizationProvider;
import com.msccruises.host.app.acs.security.provider.delegate.mapping.SecurityProviderMapper;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.client.ExternalAuthenticationInfo;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.grants.GrantResolver;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.group.GroupResolver;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.resource.ResourceKey;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.scope.ScopeResolver;
import com.msccruises.host.app.acs.services.users.UserSelfGrantsService;
import com.msccruises.host.app.resource.server.authentication.ClientType;
import lombok.AllArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@AllArgsConstructor
public class DefaultDelegateAuthorizationProvider implements DelegateAuthorizationProvider {
    public static final String USER_NOT_FOUND = "User not found";
    private final UserRepository userRepository;
    private final GroupResolver groupResolver;
    private final CrewProxy crewProxy;

    private final ScopeResolver scopeResolver;
    private final GrantResolver grantResolver;
    private final SecurityProviderMapper securityProviderMapper;
    private final UserSelfGrantsService selfGrantsService;

    private final UUID uiBusinessUnit;

    @Override
    public boolean support(@NonNull UUID uiBusinessUnit) {
        return this.uiBusinessUnit.equals(uiBusinessUnit);
    }

    @NonNull
    @Override
    public UserAuthorization authorize(@NonNull Jwt subjectToken,
                                       @NonNull ExternalAuthenticationInfo authInfo,
                                       @NonNull Set<UUID> scopes,
                                       @NonNull String neededAudience,
                                       @NonNull ResourceKey requestedResource) {
        final var userInfo = getUser(authInfo);
        final var user = userInfo.getUser();
        final var mockingOwner = userInfo.getMockingOwner();

        final var clientType = authInfo.clientType();
        final var clientSource = authInfo.clientSource();
        final var uiBusinessUnit = authInfo.uiBusinessUnit();
        final var requestedScopes = getRequestedScopes(clientType, uiBusinessUnit, scopes, user);
        final var allGrantedScopes = getAllGrantedScopes(uiBusinessUnit, user, clientType);

        final var groups = groupResolver
                .resolve(
                        uiBusinessUnit,
                        user.getId(),
                        requestedResource.id(),
                        requestedScopes,
                        clientType,
                        user.getUserType());

        final var authorizedGrants = grantResolver.resolve(
                groups,
                requestedScopes,
                requestedResource.key());

        final var authentication = securityProviderMapper.toUserAuthentication(subjectToken, user);
        return new UserAuthorization(
                authentication,
                authInfo.issuer(),
                authInfo.userId(),
                subjectToken.getExpiresAt(),
                clientType,
                clientSource,
                authInfo.uiBusinessUnit(),
                requestedScopes,
                authorizedGrants,
                neededAudience,
                mockingOwner,
                allGrantedScopes);
    }

    private SecurityUserInfo getUser(ExternalAuthenticationInfo authInfo) {
        return findByExternalId(authInfo)
                .or(() -> findBySubject(authInfo))
                .or(() -> findActiveUserByEmployeeId(authInfo))
                .map(this::retriveMockedUser)
                .orElseThrow(() -> new UsernameNotFoundException(USER_NOT_FOUND));
    }

    private Optional<User> findByExternalId(ExternalAuthenticationInfo authInfo) {
        return userRepository
                .findActiveByProviderAndExternalId(authInfo.providersKey(), authInfo.userId());
    }

    private Optional<User> findBySubject(ExternalAuthenticationInfo authInfo) {
        return userRepository.findActiveByProviderAndSubject(authInfo.providersKey(), authInfo.userId());
    }

    private Optional<User> findActiveUserByEmployeeId(ExternalAuthenticationInfo authInfo) {
        final var employeeId = getInteger(authInfo.hostId());
        if (employeeId == -1)
            return Optional.empty();

        final var user = userRepository.findActiveByEmployeeId(employeeId);
        if (user.isPresent())
            return user;

        crewProxy.requestUserPropagation(employeeId, uiBusinessUnit);
        throw new UsernameNotFoundException(USER_NOT_FOUND);
    }

    private SecurityUserInfo retriveMockedUser(User user) {
        final var mockingInfo = user.getMockingInfo();
        if (mockingInfo == null)
            return new SecurityUserInfo(user);

        final var uiMockedUser = mockingInfo.getUiMockedUser();
        if (uiMockedUser == null)
            return new SecurityUserInfo(user);

        final var until = mockingInfo.getUntil();
        if (until == null)
            return new SecurityUserInfo(user);

        if (until.isBefore(Instant.now()))
            return new SecurityUserInfo(user);

        return userRepository
                .findById(uiMockedUser)
                .map(mock -> new SecurityUserInfo(mock, user, until))
                .orElseThrow(() -> new UsernameNotFoundException(USER_NOT_FOUND));
    }

    private int getInteger(String userIdentifier) {
        try {
            return Integer.parseInt(userIdentifier);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private Set<RequestedScope> getRequestedScopes(
            ClientType clientType,
            UUID uiBusinessUnit,
            Set<UUID> scopes,
            User user) {
        final var optionalSelfShip = getOptionalSelfShip(user);
        return switch (clientType) {
            case APP -> computeAppScope(uiBusinessUnit, optionalSelfShip);
            case DASHBOARD -> scopeResolver.resolve(uiBusinessUnit, scopes, optionalSelfShip);
            case MACHINE -> scopeResolver.getAllScope(uiBusinessUnit);
        };
    }

    private Set<RequestedScope> computeAppScope(UUID uiBusinessUnit, UUID optionalSelfShip) {
        final var overallScope = scopeResolver.getOverallScope(uiBusinessUnit);

        if (optionalSelfShip != null)
            return scopeResolver.resolve(uiBusinessUnit, Set.of(overallScope, optionalSelfShip), optionalSelfShip);

        final var ashoreScope = scopeResolver.getAshoreScope(uiBusinessUnit);
        return scopeResolver.resolve(uiBusinessUnit, Set.of(overallScope, ashoreScope), null);
    }

    private UUID getOptionalSelfShip(User user) {
        final var hostUserInfo = user.getHostUserInfo();
        if (hostUserInfo == null)
            return null;

        final var actualEngagement = hostUserInfo.getActualEngagement();
        if (actualEngagement == null)
            return null;

        return actualEngagement.getUiShip();
    }

    private Collection<RequestedScope> getAllGrantedScopes(UUID uiBusinessUnit, User user, ClientType clientType) {
        final var optionalSelfShip = getOptionalSelfShip(user);
        return selfGrantsService.getGrants(uiBusinessUnit, optionalSelfShip, user.getId(), clientType).stream()
                .map(item -> new RequestedScope(item.getName(), item.getId(), item.getType(), item.getUiImage(), item.getSelfShip()))
                .toList();

    }
}
