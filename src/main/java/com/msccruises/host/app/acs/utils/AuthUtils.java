package com.msccruises.host.app.acs.utils;

import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import lombok.experimental.UtilityClass;

@UtilityClass
public class AuthUtils {
    public Integer getEmployeeIdSafe() {
        final var principalType = AuthenticatedUserInfo.getPrincipalType();
        if(PrincipalType.HOST.equals(principalType))
            return AuthenticatedUserInfo.getHostPrincipal().getEmployeeId();
        else
            return null;
    }
}
