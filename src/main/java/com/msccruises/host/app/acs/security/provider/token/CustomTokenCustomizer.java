package com.msccruises.host.app.acs.security.provider.token;

import com.msccruises.host.app.acs.security.authorization.UserAuthorization;
import com.msccruises.host.app.acs.security.provider.token.customizer.ClientSpecificTokenCustomizer;
import lombok.AllArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static com.msccruises.host.app.acs.security.provider.token.utils.ClientCustomizerUtils.nullCheckAndAddClaim;

@AllArgsConstructor
public class CustomTokenCustomizer implements OAuth2TokenCustomizer<JwtEncodingContext> {
    private final List<ClientSpecificTokenCustomizer> clientSpecificTokenCustomizers;
    private final SignatureAlgorithm signatureAlgorithm;
    private final Duration tokenDuration;

    @NonNull
    private static UserAuthorization getAuthorization(JwtEncodingContext context) {
        if (context == null || context.getAuthorization() == null)
            throw new OAuth2AuthenticationException("Authorization is required");

        final var authorization = context.getAuthorization();
        if (!(authorization instanceof UserAuthorization))
            throw new OAuth2AuthenticationException("Authorization must be an instance of UserAuthorization");

        return (UserAuthorization) authorization;
    }

    @Override
    public void customize(JwtEncodingContext context) {
        context.getJwsHeader().algorithm(signatureAlgorithm);
        context.getClaims().expiresAt(LocalDateTime.now().plus(tokenDuration).toInstant(ZoneOffset.UTC));

        final var authorization = getAuthorization(context);
        addAuthorizationInfo(authorization, context.getClaims());

        final var principalType = authorization.getUserPrincipal().getPrincipalType();

        clientSpecificTokenCustomizers
                .stream()
                .filter(customizer -> customizer.supports(principalType))
                .findFirst()
                .orElseThrow(() -> new OAuth2AuthenticationException("No customizer found for client type: " + principalType))
                .customize(context);
    }

    private void addAuthorizationInfo(UserAuthorization authorization, JwtClaimsSet.Builder claims) {
        claims.audience(List.of(authorization.getAudience()));
        nullCheckAndAddClaim(claims, "scopes", authorization.getScopes());
        nullCheckAndAddClaim(claims, "idp", authorization.getOriginalIssuer());
        nullCheckAndAddClaim(claims, "grants", authorization.getGrants());
        nullCheckAndAddClaim(claims, "uiBusinessUnit", authorization.getUiBusinessUnit());
        nullCheckAndAddClaim(claims, "clientType", authorization.getClientType());
        nullCheckAndAddClaim(claims, "clientSource", authorization.getClientSource());
        nullCheckAndAddClaim(claims, "mockingOwner", authorization.getMockingOwner());
        nullCheckAndAddClaim(claims, "ext-sub", authorization.getOriginalSubject());
        nullCheckAndAddClaim(claims, "ext-exp", authorization.getOriginalExpire());
        nullCheckAndAddClaim(claims, "allGrantedScopes", authorization.getAllGrantedScopes());
    }
}
