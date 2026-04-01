package com.msccruises.host.app.acs.services.users.location;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.services.users.location.dto.UserLocationInfo;
import org.springframework.lang.NonNull;

import java.util.UUID;

public interface UserLocationService {
    @NonNull
    UserLocationInfo getUserLocation(@NonNull UUID uiBusinessUnit, @NonNull UUID uiUser);

    @NonNull
    UserLocationInfo getUserLocation(@NonNull UUID uiBusinessUnit, @NonNull User user);
}
