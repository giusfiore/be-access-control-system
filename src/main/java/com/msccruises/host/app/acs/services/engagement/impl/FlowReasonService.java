package com.msccruises.host.app.acs.services.engagement.impl;

import com.msccruises.host.app.acs.config.FlowReasonProperties;
import com.msccruises.host.app.acs.entities.user.host.engagement.FlowReasonChange;
import com.msccruises.host.app.acs.entities.user.host.engagement.FlowReasonCluster;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FlowReasonService {

    private final FlowReasonProperties flowReasonProperties;

    public FlowReasonCluster getFlowReasonType(UUID flowReasonId) {
        if (flowReasonProperties.isEndOfContract(flowReasonId)) {
            return FlowReasonCluster.END_OF_CONTRACT;
        } else if (flowReasonProperties.isDismissal(flowReasonId)) {
            return FlowReasonCluster.DISMISSAL;
        }
        return null;
    }

    public FlowReasonChange determineChangeType(UUID oldFlowReasonId, UUID newFlowReasonId) {
        FlowReasonCluster oldType = getFlowReasonType(oldFlowReasonId);
        FlowReasonCluster newType = getFlowReasonType(newFlowReasonId);

        if (oldType == null && newType == FlowReasonCluster.END_OF_CONTRACT) {
            return FlowReasonChange.ALWAYS_END_OF_CONTRACT;
        }
        if (oldType == null && newType == FlowReasonCluster.DISMISSAL) {
            return FlowReasonChange.ALWAYS_DISMISSAL;
        }
        if (oldType == FlowReasonCluster.END_OF_CONTRACT && newType == FlowReasonCluster.END_OF_CONTRACT) {
            return FlowReasonChange.ALWAYS_END_OF_CONTRACT;
        }
        if (oldType == FlowReasonCluster.DISMISSAL && newType == FlowReasonCluster.DISMISSAL) {
            return FlowReasonChange.ALWAYS_DISMISSAL;
        }
        if (oldType == FlowReasonCluster.END_OF_CONTRACT && newType == FlowReasonCluster.DISMISSAL) {
            return FlowReasonChange.END_OF_CONTRACT_TO_DISMISSAL;
        }
        if (oldType == FlowReasonCluster.DISMISSAL && newType == FlowReasonCluster.END_OF_CONTRACT) {
            return FlowReasonChange.DISMISSAL_TO_END_OF_CONTRACT;
        }

        return null;
    }
}