package com.msccruises.host.app.acs.config.client.errors;

import com.msccruises.host.app.acs.config.client.filter.dto.RestError;
import com.msccruises.host.app.metrics.service.MonitoringService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class MongoRestErrorEventConsumer {
    private final MonitoringService monitoringService;

    public MongoRestErrorEventConsumer(MonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @EventListener
    public void handle(RestError restError) {
        monitoringService.monitorEvent("restErrors", restError);
        log.info("Saved RestError to MongoDB: {}", restError);
    }
}
