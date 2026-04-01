package com.msccruises.host.app.acs.entities.user.host;

import com.msccruises.host.app.acs.entities.org.Frontline;
import com.msccruises.host.app.acs.entities.org.Manager;
import com.msccruises.host.app.acs.entities.org.Organization;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collection;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Position {
    private UUID uiBusinessUnit;

    private String divisionName;
    private String subDivisionName;
    private String departmentName;
    private String subDepartmentName;
    private String jobName;

    private UUID uiDivision;
    private UUID uiSubDivision;
    private UUID uiDepartment;
    private UUID uiSubDepartment;
    private UUID uiJob;

    private Frontline frontline;
    private String level;
    private Collection<Manager> managers;

    public Position(Organization organization) {
        this.uiBusinessUnit = organization.getBusinessUnit().getId();

        this.divisionName = organization.getDivision().getName();
        this.subDivisionName = organization.getSubDivision().getName();
        this.departmentName = organization.getDepartment().getName();
        this.subDepartmentName = organization.getSubDepartment().getName();
        this.jobName = organization.getJob().getName();

        this.uiDivision = organization.getDivision().getId();
        this.uiSubDivision = organization.getSubDivision().getId();
        this.uiDepartment = organization.getDepartment().getId();
        this.uiSubDepartment = organization.getSubDepartment().getId();
        this.uiJob = organization.getJob().getId();

        this.frontline = organization.getJob().getFrontline();
        this.level = organization.getJob().getLevel();
        this.managers = organization.getManagers();
    }
}
