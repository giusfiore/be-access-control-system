package com.msccruises.host.app.acs.security.authorization;

import com.msccruises.host.app.acs.security.authentication.HostAppAuthenticationToken;
import com.msccruises.host.app.resource.server.authentication.ClientSource;
import com.msccruises.host.app.resource.server.authentication.ClientType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.oauth2.server.authorization.OAuth2Authorization;

import java.io.Serial;
import java.net.URL;
import java.time.Instant;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserAuthorization extends OAuth2Authorization {
    @Serial
    private static final long serialVersionUID = 2279585807984100888L;

    private HostAppAuthenticationToken userPrincipal;

    private URL originalIssuer;

    private String originalSubject;

    private Instant originalExpire;

    private ClientType clientType;

    private ClientSource clientSource;

    private UUID uiBusinessUnit;

    private Set<RequestedScope> scopes;

    private Set<AuthorizedGrant> grants;

    private String audience;

    private MockingOwner mockingOwner;

    private Collection<RequestedScope> allGrantedScopes;

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UserAuthorization that)) return false;
        if (!super.equals(o)) return false;

        return Objects.equals(userPrincipal, that.userPrincipal);
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + Objects.hashCode(userPrincipal);
        return result;
    }
}
