package com.msccruises.host.app.acs.entities.org;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BusinessUnit implements OrganizationSection {
    private UUID id;
    private String name;

    @Override
    public boolean isVisible() {
        return false;
    }

    @Override
    public OrganizationLevel getOrganizationLevel() {
        return OrganizationLevel.BUSINESS_UNIT;
    }
}
