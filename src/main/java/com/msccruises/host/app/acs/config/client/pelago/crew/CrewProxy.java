package com.msccruises.host.app.acs.config.client.pelago.crew;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import com.msccruises.host.app.acs.config.client.pelago.crew.dto.*;
import com.msccruises.host.app.acs.services.engagement.dto.EngagementProposalResponseDto;
import com.msccruises.host.app.commons.error.ServiceException;
import com.msccruises.host.app.commons.response.SingleItemResponse;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.PostExchange;

import com.msccruises.host.app.acs.config.client.pelago.crew.dto.AvailabilityDto;
import com.msccruises.host.app.acs.config.client.pelago.crew.dto.AvailabilitySetDto;
import com.msccruises.host.app.acs.config.client.pelago.crew.dto.CrewPersonalInfo;
import com.msccruises.host.app.acs.config.client.pelago.crew.dto.SetAvailabilityRto;

public interface CrewProxy {

    Logger log = LoggerFactory.getLogger(CrewProxy.class);

    @PostExchange("/event/sync")
    void requestUserPropagation(@RequestBody Set<Integer> mscIds,
                                @RequestParam(name = "events") Set<Events> events);

    @PostExchange("/event/sync")
    void requestUserPropagation(@RequestBody Set<Integer> mscIds,
                                @RequestParam(name = "events") Set<Events> events,
                                @RequestHeader(name = "selected-business-unit") UUID uiBusinessUnit);

    default void requestUserPropagation(int mscIds) {
        requestUserPropagation(
                Set.of(mscIds),
                Set.of(Events.EMPLOYEE, Events.CONTACT));
    }

    default void requestUserPropagation(int mscIds, UUID uiBusinessUnit) {
        requestUserPropagation(
                Set.of(mscIds),
                Set.of(Events.EMPLOYEE, Events.CONTACT),
                uiBusinessUnit);
    }

    @PostExchange("/timeline/engagement")
    CrewResponse<EngagementProposalResponseDto> processEngagementProposalWrapped(@RequestBody EngagementProposalWithInfoRto request);

    default EngagementProposalResponseDto processEngagementProposal(EngagementProposalWithInfoRto request) {
        log.info("Processing engagement proposal for Employee: {}", request.getUiEmployee());
        final var response = processEngagementProposalWrapped(request);
        if(response.getCode() != 0) {
            throw new ServiceException(String.format("Error processing engagement proposal, code: %s, message: %s", response.getCode(), response.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);
        }
        return response.getResult();
    }

    enum Events {
        EMPLOYEE,
        CONTACT,
        TIMELINE
    }

    @GetExchange("/{uiEmployee}/timeline/self/availability")
    SingleItemResponse<AvailabilityDto> verifySelfAvailability(@PathVariable UUID uiEmployee,
                                                               @NotNull @RequestParam("fromDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate);

    @PostExchange("/{uiEmployee}/timeline/self/availability")
    SingleItemResponse<AvailabilitySetDto> manageSelfAvailability(@PathVariable UUID uiEmployee,
                                              @RequestBody SetAvailabilityRto request);
    
    @GetExchange("/employees/{uiEmployee}/personal-info")
    ResponseEntity<CrewPersonalInfo> personalInfo(@PathVariable UUID uiEmployee);

    @GetExchange("/employees/{uiEmployee}/info-seniority")
    ResponseEntity<String> typeCrewSeniority(@PathVariable UUID uiEmployee);
}
