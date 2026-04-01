package com.msccruises.host.app.acs.security.client;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.web.authentication.AuthenticationConverter;

public class TokenExchangeClientAuthenticationConverter implements AuthenticationConverter {
    @Override
    public Authentication convert(HttpServletRequest request) {
        final var grantTypes = request
                .getParameterMap()
                .get("grant_type");

        if (grantTypes == null || grantTypes.length == 0)
            return null;

        if (grantTypes.length > 1)
            throw new OAuth2AuthenticationException(OAuth2ErrorCodes.INVALID_REQUEST);

        if (!"urn:ietf:params:oauth:grant-type:token-exchange".equals(grantTypes[0]))
            return null;

        return new TokenExchangeClientAuthenticationToken();
    }
}
