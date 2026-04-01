package com.msccruises.host.app.acs.security.authentication;

import java.util.UUID;

public interface HumanUserPrincipal extends IdentifiedUserPrincipal {
    String getFirstName();

    String getLastName();

    String getEmail();

    UUID getUiImage();
}
