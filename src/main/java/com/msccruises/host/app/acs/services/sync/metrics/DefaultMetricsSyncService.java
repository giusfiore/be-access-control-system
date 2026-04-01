package com.msccruises.host.app.acs.services.sync.metrics;

import lombok.AllArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class DefaultMetricsSyncService implements MetricsSyncService {
    private final ActionsSyncService actionsSyncService;
    private final StatusSyncService statusSyncService;

    @Async
    @Override
    public void syncStatuses() {
        statusSyncService.syncStatus();
    }

    @Async
    @Override
    public void syncActions() {
        actionsSyncService.syncActions();
    }
}
