package com.msccruises.host.app.acs.security.provider.token.customizer;

import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;

public interface ClientSpecificTokenCustomizer {
    boolean supports(PrincipalType userType);

    void customize(JwtEncodingContext clientType);
}
