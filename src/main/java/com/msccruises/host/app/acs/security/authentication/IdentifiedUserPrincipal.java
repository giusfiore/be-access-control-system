package com.msccruises.host.app.acs.security.authentication;

import org.springframework.lang.NonNull;

import java.util.UUID;

public interface IdentifiedUserPrincipal extends TypedUserPrincipal {
    @NonNull
    String getFullName();

    UUID getUiUser();
}
