package com.msccruises.host.app.acs.security.client;

import org.springframework.security.authentication.AbstractAuthenticationToken;

import java.io.Serial;
import java.util.List;

public class TokenExchangeClientAuthenticationToken extends AbstractAuthenticationToken {
    @Serial
    private static final long serialVersionUID = 1156230830179925247L;

    public TokenExchangeClientAuthenticationToken() {
        super(List.of());
    }

    public Object getCredentials() {
        return "anonymous-token-exchange";
    }

    public Object getPrincipal() {
        return "anonymous";
    }

    @Override
    public boolean isAuthenticated() {
        return true;
    }
}
