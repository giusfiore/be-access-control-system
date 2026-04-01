package com.msccruises.host.app.acs.security.authentication.imp;

import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import lombok.Getter;
import lombok.Setter;
import org.springframework.lang.NonNull;

import java.util.UUID;

@Getter
@Setter
public class HostTechUserPrincipal extends TechUserPrincipal {
    private UUID uiEmployee;
    private Integer employeeId;

    private HostEngagement lastEngagement;
    private HostEngagement actualEngagement;
    private HostEngagement nextEngagement;

    private Position position;

    @NonNull
    @Override
    public PrincipalType getPrincipalType() {
        return PrincipalType.HOST;
    }
}
