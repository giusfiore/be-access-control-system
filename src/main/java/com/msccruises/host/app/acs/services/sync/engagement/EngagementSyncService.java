package com.msccruises.host.app.acs.services.sync.engagement;

import com.msccruises.host.app.acs.entities.user.User;

public interface EngagementSyncService {
    void syncEngagement();

    User syncEngagement(User user);
}
