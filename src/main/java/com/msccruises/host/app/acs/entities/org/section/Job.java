package com.msccruises.host.app.acs.entities.org.section;

import com.msccruises.host.app.acs.entities.org.Frontline;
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
public class Job implements OrganizationSection {
    private UUID id;
    private String name;
    private boolean isVisible;
    private Frontline frontline;
    private String level;

    public Job(UUID id, String name, Frontline frontline, String level) {
        this.id = id;
        this.name = name;
        this.isVisible = true;
        this.frontline = frontline;
        this.level = level;
    }

    @Override
    public OrganizationLevel getOrganizationLevel() {
        return OrganizationLevel.JOB;
    }
}
