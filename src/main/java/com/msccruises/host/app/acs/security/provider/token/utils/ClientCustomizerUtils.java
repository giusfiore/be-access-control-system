package com.msccruises.host.app.acs.security.provider.token.utils;

import com.msccruises.host.app.acs.security.authentication.HumanUserPrincipal;
import com.msccruises.host.app.acs.security.authentication.IdentifiedUserPrincipal;
import lombok.experimental.UtilityClass;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;

import java.time.temporal.Temporal;

@UtilityClass
public class ClientCustomizerUtils {
    public static void nullCheckAndAddClaim(@NonNull JwtClaimsSet.Builder claims, @NonNull String key, @Nullable Object value) {
        if (value != null)
            claims.claim(key, serializeValue(value));
    }

    @NonNull
    private static Object serializeValue(@NonNull Object value) {
        if (value instanceof String)
            return value;
        else if (value instanceof Temporal)
            return value.toString();
        else
            return value;
    }

    public static void addTypedPrincipalInfo(JwtClaimsSet.Builder claims, IdentifiedUserPrincipal identifiedUserPrincipal) {
        nullCheckAndAddClaim(claims, "uiUser", identifiedUserPrincipal.getUiUser());
        nullCheckAndAddClaim(claims, "userType", identifiedUserPrincipal.getPrincipalType());
    }

    public static void addHumanPrincipalInfo(JwtClaimsSet.Builder claims, HumanUserPrincipal humanPrincipal) {
        nullCheckAndAddClaim(claims, "uiUser", humanPrincipal.getUiUser());
        nullCheckAndAddClaim(claims, "firstName", humanPrincipal.getFirstName());
        nullCheckAndAddClaim(claims, "lastName", humanPrincipal.getLastName());
        nullCheckAndAddClaim(claims, "email", humanPrincipal.getEmail());
        nullCheckAndAddClaim(claims, "uiImage", humanPrincipal.getUiImage());
    }
}
