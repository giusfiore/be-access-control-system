package com.msccruises.host.app.acs.services.account;

import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountActionRequest {
    private UUID principalBusinessUnit;
    private PrincipalType principalType;
    private Integer employeeId;

    public boolean hasGrantOn(UUID uiBusinessUnit) {
        if (PrincipalType.MACHINE.equals(principalType))
            return true;

        return principalBusinessUnit.equals(uiBusinessUnit);
    }
}
