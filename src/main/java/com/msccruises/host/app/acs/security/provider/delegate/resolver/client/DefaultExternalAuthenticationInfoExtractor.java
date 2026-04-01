package com.msccruises.host.app.acs.security.provider.delegate.resolver.client;

import com.msccruises.host.app.acs.entities.idp.IdentityProvider;
import com.msccruises.host.app.acs.entities.idp.IdentityProviderRepository;
import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import com.msccruises.host.app.resource.server.authentication.ClientSource;
import com.msccruises.host.app.resource.server.authentication.ClientType;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.authentication.ProviderNotFoundException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
@org.springframework.context.annotation.Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class DefaultExternalAuthenticationInfoExtractor implements ExternalAuthenticationInfoExtractor {
    private final ConcurrentHashMap<String, ProviderInfo> providersInfo;

    public DefaultExternalAuthenticationInfoExtractor(IdentityProviderRepository repository) {
        providersInfo = new ConcurrentHashMap<>();
        for (IdentityProvider identityProvider : repository.findAll()) {
            addClients(identityProvider);
        }
    }

    private static Optional<String> getClaimAsString(Jwt jwt, String key) {
        return Optional
                .ofNullable(jwt.getClaimAsString(key));
    }

    private void addClients(IdentityProvider identityProvider) {
        final var issuer = identityProvider.getIssuerUri();
        final var issuerKey = issuer.toString().toLowerCase();
        final var clientIdClaimKey = identityProvider.getClientIdClaimKey();
        final var hostIdClaimKey = identityProvider.getHostIdClaimKey();
        final var userIdClaimKey = identityProvider.getUserIdClaimKey();
        final var uiBusinessUnit = identityProvider.getUiBusinessUnit();
        final var providerKey = identityProvider.getProviderKey();

        final var clients = identityProvider
                .getKnownClient()
                .entrySet()
                .stream()
                .map(entry -> new Clients(
                        entry.getValue().getClientType(),
                        entry.getValue().getClientSource(),
                        entry.getKey()))
                .toList();

        providersInfo.put(issuerKey,
                new ProviderInfo(
                        uiBusinessUnit,
                        clientIdClaimKey,
                        hostIdClaimKey,
                        userIdClaimKey,
                        providerKey,
                        issuer,
                        clients));
    }

    @NonNull
    @Override
    public ExternalAuthenticationInfo resolve(Jwt jwt) {
        final var issuer = jwt.getIssuer();
        if (issuer == null)
            throw new ProviderNotFoundException("Issuer not present in token");

        final var issuerKey = issuer.toString().toLowerCase();
        final var providerInfo = providersInfo.get(issuerKey);
        if (providerInfo == null)
            throw new ProviderNotFoundException("Unknown provider");

        final var clientId = getClaimAsString(jwt, providerInfo.clientIdClaimKey())
                .orElseThrow(() -> new InsufficientAuthenticationException("Client id not found in token"));

        final var userId = getClaimAsString(jwt, providerInfo.userIdClaimKey())
                .or(() -> getClaimAsString(jwt, "sub"))
                .orElseThrow(() -> new InsufficientAuthenticationException("User id not found in token"));

        final var hostId = getClaimAsString(jwt, providerInfo.hostIdClaimKey())
                .orElse("-1");

        final var client = providerInfo
                .clients()
                .stream()
                .filter(c -> c.clientKey().equals(clientId))
                .findFirst()
                .orElseThrow(() -> new InsufficientAuthenticationException("Client unknown"));

        return new ExternalAuthenticationInfo(
                providerInfo.uiBusinessUnit(),
                providerInfo.issuer(),
                providerInfo.providersKey(),
                client.clientType(),
                client.clientSource(),
                userId,
                hostId);
    }

    private record ProviderInfo(UUID uiBusinessUnit,
                                String clientIdClaimKey,
                                String hostIdClaimKey,
                                String userIdClaimKey,
                                ProvidersKey providersKey,
                                URL issuer,
                                List<Clients> clients) {
    }

    private record Clients(ClientType clientType,
                           ClientSource clientSource,
                           String clientKey) {
    }
}
