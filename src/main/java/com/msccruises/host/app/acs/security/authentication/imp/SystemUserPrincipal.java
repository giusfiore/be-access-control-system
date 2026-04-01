package com.msccruises.host.app.acs.security.authentication.imp;

import com.msccruises.host.app.acs.security.authentication.IdentifiedUserPrincipal;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.lang.NonNull;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SystemUserPrincipal implements IdentifiedUserPrincipal {
    private UUID uiUser;

    @NonNull
    @Override
    public PrincipalType getPrincipalType() {
        return PrincipalType.MACHINE;
    }

    @NonNull
    @Override
    public String getFullName() {
        return "system";
    }
}
