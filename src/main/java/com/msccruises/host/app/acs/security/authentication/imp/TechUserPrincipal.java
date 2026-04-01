package com.msccruises.host.app.acs.security.authentication.imp;

import com.msccruises.host.app.acs.security.authentication.HumanUserPrincipal;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.lang.NonNull;

import java.util.UUID;

@Getter
@Setter
public class TechUserPrincipal implements HumanUserPrincipal {
    private UUID uiUser;
    private String firstName;
    private String lastName;
    private String email;
    private UUID uiImage;

    @NonNull
    @Override
    public PrincipalType getPrincipalType() {
        return PrincipalType.TECHNICAL;
    }

    @NonNull
    @Override
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
