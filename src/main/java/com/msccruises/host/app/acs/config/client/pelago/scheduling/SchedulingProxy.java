package com.msccruises.host.app.acs.config.client.pelago.scheduling;

import com.msccruises.host.app.acs.config.client.pelago.scheduling.dto.EngagementProposalInfoDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

import java.util.UUID;

public interface SchedulingProxy {

    @GetExchange("/engagement-proposal-info/{uiCandidates}")
    EngagementProposalInfoDto getEngagementProposalInfo(@PathVariable UUID uiCandidates);
}