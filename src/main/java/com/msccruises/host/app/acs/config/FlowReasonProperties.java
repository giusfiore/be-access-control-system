package com.msccruises.host.app.acs.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Data
@Component
@ConfigurationProperties(prefix = "ui-flow-reason")
public class FlowReasonProperties {
    private List<UUID> endOfContract;
    private List<UUID> dismissal;

    public boolean isEndOfContract(UUID flowReasonId) {
        if (flowReasonId == null || endOfContract == null) {
            return false;
        }
        return endOfContract.contains(flowReasonId);
    }

    public boolean isDismissal(UUID flowReasonId) {
        if (flowReasonId == null || dismissal == null) {
            return false;
        }
        return dismissal.contains(flowReasonId);
    }
}