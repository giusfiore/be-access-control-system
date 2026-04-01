package com.msccruises.host.app.acs.services.sync.organization.repositories.entities;

import com.msccruises.host.app.acs.entities.org.Frontline;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class PelagoOrganizationSection {
    private String level;
    private Frontline frontline;
    private UUID uiJob;
    private String jobName;
    private UUID uiSubDepItem;
    private String subDepName;
    private UUID uiDepItem;
    private String depName;
    private UUID uiSubDivItem;
    private String subDivName;
    private UUID uiDivItem;
    private String divName;
    private UUID uiBusinessUnit;
    private String businessUnitName;
}
