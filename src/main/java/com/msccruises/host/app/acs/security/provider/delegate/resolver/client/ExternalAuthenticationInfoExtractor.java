package com.msccruises.host.app.acs.security.provider.delegate.resolver.client;

import org.springframework.lang.NonNull;
import org.springframework.security.oauth2.jwt.Jwt;

public interface ExternalAuthenticationInfoExtractor {
    @NonNull
    ExternalAuthenticationInfo resolve(Jwt jwt);
}
