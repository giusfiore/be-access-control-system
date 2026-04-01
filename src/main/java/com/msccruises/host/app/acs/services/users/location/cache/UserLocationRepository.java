package com.msccruises.host.app.acs.services.users.location.cache;

import com.msccruises.host.app.acs.services.users.location.dto.UserLocationInfo;
import org.springframework.lang.Nullable;

import java.util.UUID;

public interface UserLocationRepository {
    @Nullable
    UserLocationInfo get(UUID uiUser);

    void save(UUID uiUser, UserLocationInfo userLocationInfo);
}

