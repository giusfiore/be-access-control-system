package com.msccruises.host.app.acs.security.provider.token.customizer;

import com.msccruises.host.app.acs.security.authentication.imp.TechUserPrincipal;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import org.springframework.lang.NonNull;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.stereotype.Component;

import static com.msccruises.host.app.acs.security.provider.token.utils.ClientCustomizerUtils.addHumanPrincipalInfo;
import static com.msccruises.host.app.acs.security.provider.token.utils.ClientCustomizerUtils.addTypedPrincipalInfo;

@Component
public class TechnicalUserTokenCustomizer implements ClientSpecificTokenCustomizer {
    @Override
    public boolean supports(PrincipalType userType) {
        return PrincipalType.TECHNICAL.equals(userType);
    }

    @Override
    public void customize(JwtEncodingContext context) {
        final var principal = getPrincipal(context);

        final var claims = context.getClaims();
        addTypedPrincipalInfo(claims, principal);
        addHumanPrincipalInfo(claims, principal);
    }

    @NonNull
    private TechUserPrincipal getPrincipal(JwtEncodingContext context) {
        if (context == null || context.getPrincipal() == null)
            throw new OAuth2AuthenticationException("Principal is required");

        Object principal = context.getPrincipal().getPrincipal();
        if (principal instanceof TechUserPrincipal hostUserPrincipal)
            return hostUserPrincipal;

        throw new OAuth2AuthenticationException("for the client DASHBOARD the entity must be instance of UserPrincipal");
    }
}
