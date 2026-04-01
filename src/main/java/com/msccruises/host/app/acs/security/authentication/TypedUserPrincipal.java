package com.msccruises.host.app.acs.security.authentication;

import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import org.springframework.lang.NonNull;

public interface TypedUserPrincipal {
    @NonNull
    PrincipalType getPrincipalType();
}
