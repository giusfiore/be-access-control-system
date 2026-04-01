package com.msccruises.host.app.acs.security.authentication;

import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import lombok.Getter;
import org.springframework.security.core.Transient;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.AbstractOAuth2TokenAuthenticationToken;
import org.springframework.util.StringUtils;

import java.io.Serial;
import java.util.Map;
import java.util.Objects;

@Getter
@Transient
public class HostAppAuthenticationToken extends AbstractOAuth2TokenAuthenticationToken<Jwt> {
    @Serial
    private static final long serialVersionUID = 5653306494578982448L;

    private final String fullName;
    private final PrincipalType principalType;

    public HostAppAuthenticationToken(Jwt token, IdentifiedUserPrincipal principal) {
        super(token, principal, null, null);

        this.fullName = StringUtils.hasText(principal.getFullName())
                ? principal.getFullName()
                : principal.getUiUser().toString();

        this.principalType = principal.getPrincipalType();

        this.setAuthenticated(true);
    }

    @Override
    public Map<String, Object> getTokenAttributes() {
        return this.getToken().getClaims();
    }

    @Override
    public String getName() {
        return this.fullName;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HostAppAuthenticationToken that)) return false;
        if (!super.equals(o)) return false;

        return Objects.equals(super.getToken(), that.getToken());
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + Objects.hashCode(super.getToken());
        return result;
    }
}
