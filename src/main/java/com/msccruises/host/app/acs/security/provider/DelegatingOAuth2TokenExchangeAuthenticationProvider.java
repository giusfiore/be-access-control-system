package com.msccruises.host.app.acs.security.provider;


import com.msccruises.host.app.acs.security.client.TokenExchangeClientAuthenticationToken;
import com.msccruises.host.app.acs.security.provider.delegate.DelegateAuthorizationProvider;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.client.ExternalAuthenticationInfoExtractor;
import com.msccruises.host.app.acs.security.provider.delegate.resolver.resource.ResourceResolver;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.authorization.OAuth2TokenType;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2AccessTokenAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.authentication.OAuth2TokenExchangeAuthenticationToken;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.context.AuthorizationServerContextHolder;
import org.springframework.security.oauth2.server.authorization.token.DefaultOAuth2TokenContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenGenerator;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@AllArgsConstructor
public class DelegatingOAuth2TokenExchangeAuthenticationProvider implements AuthenticationProvider {
    private static final String ERROR_URI = "https://datatracker.ietf.org/doc/html/rfc6749#section-5.2";
    public static final String ANONYMOUS = "anonymous";

    private static final RegisteredClient ANONYMOUS_CLIENT = RegisteredClient
            .withId(ANONYMOUS)
            .clientId(ANONYMOUS)
            .clientName(ANONYMOUS)
            .authorizationGrantType(AuthorizationGrantType.TOKEN_EXCHANGE)
            .build();

    private final List<DelegateAuthorizationProvider> subjectAuthenticationProviders;
    private final OAuth2TokenGenerator<Jwt> tokenGenerator;
    private final JwtDecoder jwtDecoder;
    private final ExternalAuthenticationInfoExtractor externalAuthenticationInfoExtractor;
    private final ResourceResolver resourceResolver;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        final var tokenExchangeAuthentication = (OAuth2TokenExchangeAuthenticationToken) authentication;

        if (!TokenExchangeClientAuthenticationToken.class.isAssignableFrom(authentication.getPrincipal().getClass()))
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_CLIENT);
        final var clientPrincipal = (TokenExchangeClientAuthenticationToken) authentication.getPrincipal();

        if (log.isTraceEnabled())
            log.trace("Retrieved registered client");

        final var requestedResource = getUniqueUri(tokenExchangeAuthentication.getResources());
        final var scopes = tokenExchangeAuthentication.getScopes();
        final var neededAudience = getUniqueElement(tokenExchangeAuthentication.getAudiences());

        final var actorToken = tokenExchangeAuthentication.getActorToken();
        final var actorTokenType = tokenExchangeAuthentication.getActorTokenType();
        if (actorToken != null || actorTokenType != null)
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.UNSUPPORTED_RESPONSE_TYPE);

        final var subjectTokenRaw = tokenExchangeAuthentication.getSubjectToken();

        final var uiResource = resourceResolver.resolve(requestedResource);
        final var subjectToken = jwtDecoder.decode(subjectTokenRaw);
        final var authenticationInfo = externalAuthenticationInfoExtractor.resolve(subjectToken);

        final var subjectAuthorization = this.subjectAuthenticationProviders
                .stream()
                .filter(provider -> provider.support(authenticationInfo.uiBusinessUnit()))
                .findFirst()
                .orElseThrow(() -> new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_REQUEST))
                .authorize(subjectToken, authenticationInfo, getScope(scopes), neededAudience, uiResource);

        final var tokenContext = DefaultOAuth2TokenContext.builder()
                .registeredClient(ANONYMOUS_CLIENT)
                .authorization(subjectAuthorization)
                .principal(subjectAuthorization.getUserPrincipal())
                .authorizationServerContext(AuthorizationServerContextHolder.getContext())
                .authorizedScopes(scopes)
                .tokenType(OAuth2TokenType.ACCESS_TOKEN)
                .authorizationGrantType(AuthorizationGrantType.TOKEN_EXCHANGE)
                .authorizationGrant(tokenExchangeAuthentication)
                .build();

        final var generatedAccessToken = this.tokenGenerator.generate(tokenContext);
        if (generatedAccessToken == null)
            throw new OAuth2AuthenticationException(
                    new OAuth2Error(
                            OAuth2ErrorCodes.SERVER_ERROR,
                            "The token generator failed to generate the access token.",
                            ERROR_URI));

        if (log.isTraceEnabled())
            log.trace("Generated access token");

        final var oAuth2AccessToken = new OAuth2AccessToken(
                OAuth2AccessToken.TokenType.BEARER,
                generatedAccessToken.getTokenValue(),
                generatedAccessToken.getIssuedAt(),
                generatedAccessToken.getExpiresAt(),
                scopes);

        return new OAuth2AccessTokenAuthenticationToken(
                ANONYMOUS_CLIENT,
                clientPrincipal,
                oAuth2AccessToken);
    }

    private Set<UUID> getScope(Set<String> scopes) {
        final var mappedScopes = new HashSet<UUID>();

        for (String scope : scopes) {
            try {
                mappedScopes.add(UUID.fromString(scope));
            } catch (IllegalArgumentException e) {
                throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_REQUEST);
            }
        }

        return mappedScopes;
    }

    private URI getUniqueUri(Set<String> resources) {
        try {
            return new URI(getUniqueElement(resources));
        } catch (URISyntaxException e) {
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_REQUEST);
        }
    }

    private String getUniqueElement(Set<String> elements) {
        if (elements == null || elements.isEmpty())
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_REQUEST);

        if (elements.size() > 1)
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_REQUEST);

        return elements
                .stream()
                .findFirst()
                .orElseThrow(() -> new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_REQUEST));
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return OAuth2TokenExchangeAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
