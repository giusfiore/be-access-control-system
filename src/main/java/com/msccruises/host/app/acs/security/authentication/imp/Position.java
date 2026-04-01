package com.msccruises.host.app.acs.security.authentication.imp;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class Position {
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
}
