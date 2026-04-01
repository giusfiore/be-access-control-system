package com.msccruises.host.app.acs.entities.org.section;

import com.msccruises.host.app.acs.entities.org.OrganizationLevel;
import com.msccruises.host.app.acs.entities.org.OrganizationSection;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubDepartment implements OrganizationSection {
    private UUID id;
    private String name;
    private boolean isVisible;

    public SubDepartment(UUID id, String name) {
        this.id = id;
        this.name = name;
        this.isVisible = true;
    }

    @Override
    public OrganizationLevel getOrganizationLevel() {
        return OrganizationLevel.SUB_DEPARTMENT;
    }
}
