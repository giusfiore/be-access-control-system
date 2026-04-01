package com.msccruises.host.app.acs.security.provider.token.customizer;

import com.msccruises.host.app.acs.security.authentication.imp.HostTechUserPrincipal;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import org.springframework.lang.NonNull;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.stereotype.Component;

import static com.msccruises.host.app.acs.security.provider.token.utils.ClientCustomizerUtils.*;

@Component
public class HostUserTokenCustomizer implements ClientSpecificTokenCustomizer {
    @Override
    public boolean supports(PrincipalType userType) {
        return PrincipalType.HOST.equals(userType);
    }

    @Override
    public void customize(JwtEncodingContext context) {
        final var principal = getPrincipal(context);

        final var claims = context.getClaims();
        addTypedPrincipalInfo(claims, principal);
        addHumanPrincipalInfo(claims, principal);
        completeWithHostInfo(claims, principal);
    }

    private void completeWithHostInfo(JwtClaimsSet.Builder claims, HostTechUserPrincipal principal) {
        nullCheckAndAddClaim(claims, "uiEmployee", principal.getUiEmployee());
        nullCheckAndAddClaim(claims, "employeeId", principal.getEmployeeId());

        nullCheckAndAddClaim(claims, "lastEngagement", principal.getLastEngagement());
        nullCheckAndAddClaim(claims, "actualEngagement", principal.getActualEngagement());
        nullCheckAndAddClaim(claims, "nextEngagement", principal.getNextEngagement());

        nullCheckAndAddClaim(claims, "position", principal.getPosition());
    }

    @NonNull
    private HostTechUserPrincipal getPrincipal(JwtEncodingContext context) {
        if (context == null || context.getPrincipal() == null)
            throw new OAuth2AuthenticationException("Principal is required");

        Object principal = context.getPrincipal().getPrincipal();
        if (principal instanceof HostTechUserPrincipal hostUserPrincipal)
            return hostUserPrincipal;

        throw new OAuth2AuthenticationException("for the client APP the entity must be an instance of HostUserPrincipal");
    }
}
