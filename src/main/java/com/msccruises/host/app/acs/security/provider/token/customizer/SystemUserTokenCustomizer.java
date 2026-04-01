package com.msccruises.host.app.acs.security.provider.token.customizer;

import com.msccruises.host.app.acs.security.authentication.imp.SystemUserPrincipal;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import org.springframework.lang.NonNull;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.stereotype.Component;

import static com.msccruises.host.app.acs.security.provider.token.utils.ClientCustomizerUtils.addTypedPrincipalInfo;

@Component
public class SystemUserTokenCustomizer implements ClientSpecificTokenCustomizer {
    @Override
    public boolean supports(PrincipalType principalType) {
        return PrincipalType.MACHINE.equals(principalType);
    }

    @Override
    public void customize(JwtEncodingContext context) {
        final var principal = getPrincipal(context);

        final var claims = context.getClaims();
        addTypedPrincipalInfo(claims, principal);
    }


    @NonNull
    private SystemUserPrincipal getPrincipal(JwtEncodingContext context) {
        if (context == null || context.getPrincipal() == null)
            throw new OAuth2AuthenticationException("Principal is required");

        final var principal = context.getPrincipal().getPrincipal();
        if (principal instanceof SystemUserPrincipal systemUserPrincipal)
            return systemUserPrincipal;

        throw new OAuth2AuthenticationException("for the client SYSTEM the entity must be an instance of MachinePrincipal");
    }
}
