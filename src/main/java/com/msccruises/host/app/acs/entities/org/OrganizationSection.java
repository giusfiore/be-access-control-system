package com.msccruises.host.app.acs.entities.org;

import java.util.UUID;

public interface OrganizationSection {
    UUID getId();

    String getName();

    boolean isVisible();

    OrganizationLevel getOrganizationLevel();
}
