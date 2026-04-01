package com.msccruises.host.app.acs.services.monitoring;

import com.msccruises.host.app.acs.config.client.pelago.processor.dto.OktaAccountInfoRto;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.host.engagement.Engagement;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.util.UUID;

public interface AcsMonitoringService {
    void monitorActivity(OktaAccountInfoRto request);

    void monitorEngagement(UUID uiUser, Engagement engagement);

    void deleteMonitoredEngagement(UUID uiUser, Engagement engagement);

    void monitorAccount(@NonNull UUID uiBusinessUnit,
                        @NonNull User user,
                        @Nullable String accountReference);
}
