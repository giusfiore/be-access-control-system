package com.msccruises.host.app.acs.services.engagement.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.msccruises.host.app.acs.config.client.pelago.accounting.AccountingProxy;
import com.msccruises.host.app.acs.config.client.pelago.commons.CommonsProxy;
import com.msccruises.host.app.acs.config.client.pelago.crew.CrewProxy;
import com.msccruises.host.app.acs.config.client.pelago.crew.dto.EngagementProposalWithInfoRto;
import com.msccruises.host.app.acs.config.client.pelago.scheduling.SchedulingProxy;
import com.msccruises.host.app.acs.config.client.pelago.scheduling.dto.EngagementProposalInfoDto;
import com.msccruises.host.app.acs.config.client.pelago.ship_itinerary.ShipItineraryProxy;
import com.msccruises.host.app.acs.config.client.pelago.ship_itinerary.dto.PortInfoDto;
import com.msccruises.host.app.acs.config.client.pelago.ship_itinerary.dto.ShipPortTimelineDto;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.entities.user.host.engagement.Engagement;
import com.msccruises.host.app.acs.entities.user.host.engagement.EngagementStatus;
import com.msccruises.host.app.acs.entities.user.host.engagement.FlowReasonChange;
import com.msccruises.host.app.acs.entities.user.host.engagement.FlowReasonCluster;
import com.msccruises.host.app.acs.services.engagement.EngagementService;
import com.msccruises.host.app.acs.services.engagement.dto.*;
import com.msccruises.host.app.acs.services.engagement.mapper.EngagementMapper;
import com.msccruises.host.app.acs.services.engagement.rto.EngagementProposalResponseRto;
import com.msccruises.host.app.acs.services.engagement.rto.ProposalResponse;
import com.msccruises.host.app.commons.error.ElementNotFoundException;
import com.msccruises.host.app.commons.error.ServiceException;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Slf4j
public class EngagementServiceImpl implements EngagementService {

    private final UserRepository userRepository;
    private final EngagementMapper engagementMapper;
    private final ShipItineraryProxy shipItineraryProxy;
    private final AccountingProxy accountingProxy;
    private final CommonsProxy commonsProxy;
    private final FlowReasonService flowReasonService;
    private final CrewProxy crewProxy;
    private final SchedulingProxy schedulingProxy;

    @Override
    public EngagementResponseDto getEngagements() {
        UUID userId = AuthenticatedUserInfo.getHostPrincipal().getUiUser();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ElementNotFoundException("User not found: " + userId));

        List<Engagement> engagements = user.getHostUserInfo().getEngagements();

        LocalDate today = LocalDate.now();

        // New engagements - filter by PROPOSAL status
        List<EngagementDto> newEngagementDtos = engagements.stream()
                .filter(e -> e.getStatus() == EngagementStatus.PROPOSAL)
                .map(e -> engagementMapper.toEngagementDto(e, EngagementType.NEW))
                .toList();

        List<EngagementDto> currentEngagementDtos = engagements.stream()
                .filter(e -> e.getStatus() == EngagementStatus.ONBOARD &&
                        !today.isBefore(e.getCheckIn()) &&
                        !today.isAfter(e.getCheckOut()))
                .map(e -> engagementMapper.toEngagementDto(e, EngagementType.CURRENT))
                .toList();

        List<EngagementDto> futureEngagementDtos = engagements.stream()
                .filter(e -> e.getStatus() == EngagementStatus.ACCEPTED &&
                        today.isBefore(e.getCheckOut()))
                .map(e -> engagementMapper.toEngagementDto(e, EngagementType.FUTURE))
                .toList();

        List<EngagementDto> pastEngagementDtos = engagements.stream()
                .filter(e -> today.isAfter(e.getCheckOut()))
                .map(e -> engagementMapper.toEngagementDto(e, EngagementType.PAST))
                .toList();

        return new EngagementResponseDto(newEngagementDtos, currentEngagementDtos, futureEngagementDtos, pastEngagementDtos);
    }

    @Override
    public EngagementDetailDto getEngagement(UUID engagementUi) {
        UUID userId = AuthenticatedUserInfo.getHostPrincipal().getUiUser();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ElementNotFoundException("User not found: " + userId));

        Engagement engagement = user.getHostUserInfo().getEngagements().stream()
                .filter(e -> e.getPelagoKey().equals(engagementUi))
                .findFirst()
                .orElseThrow(() -> new ElementNotFoundException("Engagement not found: " + engagementUi));

        // Determine engagement type
        LocalDate today = LocalDate.now();
        EngagementType engagementType = determineEngagementType(engagement, today);

        // Enrich data using ShipItineraryProxy
        PortInfoDto signInPortInfo = getShipItinerary(engagement.getUiShip(), engagement.getCheckIn());
        PortInfoDto signOutPortInfo = null;

        // Only fetch sign-out port if it should be displayed
        if (engagementMapper.shouldShowPortInfo(engagement, engagementType)) {
            signOutPortInfo = getShipItinerary(engagement.getUiShip(), engagement.getCheckOut());
        }

        return engagementMapper.toEngagementDetailDto(engagement, signInPortInfo, signOutPortInfo, engagementType);
    }

    private EngagementType determineEngagementType(Engagement engagement, LocalDate today) {
        if (engagement.getStatus() == EngagementStatus.PROPOSAL) {
            return EngagementType.NEW;
        } else if (today.isAfter(engagement.getCheckOut())) {
            return EngagementType.PAST;
        } else if (engagement.getStatus() == EngagementStatus.ACCEPTED && today.isBefore(engagement.getCheckIn())) {
            return EngagementType.FUTURE;
        } else {
            return EngagementType.CURRENT;
        }
    }


    private PortInfoDto getShipItinerary(UUID uiShip, LocalDate portDate) {
        return shipItineraryProxy.getShipPortTimeline(
                        uiShip,
                        portDate,
                        portDate)
                .stream()
                .findFirst()
                .map(ShipPortTimelineDto::getPort)
                .orElseThrow(() -> new ElementNotFoundException("Port not found for engagement: " + uiShip + " on date: " + portDate));
    }

    @Override
    public FileResponseDto downloadContractFile(UUID contractPdf) {
        final var uiUser = AuthenticatedUserInfo.getUiUser();

        final var isFilePresent = userRepository.existsContractFile(uiUser, contractPdf);
        if (!isFilePresent)
            throw new ElementNotFoundException("Contract file not found for uiEmployee: " + uiUser);

        return engagementMapper.toFileResponse(accountingProxy.contractDownload(contractPdf.toString()));
    }

    @Override
    public FileResponseDto downloadDisembarkationLetterFile(UUID disembarkationLetterPdf) {
        final var uiUser = AuthenticatedUserInfo.getUiUser();

        final var isFilePresent = userRepository.existsDisembarkationLetterFile(uiUser, disembarkationLetterPdf);
        if (!isFilePresent)
            throw new ElementNotFoundException("Disembarkation letter file not found for uiEmployee: " + uiUser);

        final var fssResponseItemDto = accountingProxy.contractDownload(disembarkationLetterPdf.toString());
        return engagementMapper.toFileResponse(fssResponseItemDto);
    }

    @Override
    public EngagementProposalResponseDto respondToEngagementProposal(UUID uiUser, UUID uiEngagement, EngagementProposalResponseRto request) {
        User user = userRepository.findById(uiUser)
                .orElseThrow(() -> new ElementNotFoundException("User not found: " + uiUser));

        Engagement engagement = user.getHostUserInfo().getEngagements().stream()
                .filter(e -> e.getPelagoKey().equals(uiEngagement))
                .findFirst()
                .orElseThrow(() -> new ElementNotFoundException("Engagement not found: " + uiEngagement));

        if (engagement.getStatus() != EngagementStatus.PROPOSAL) {
            throw new IllegalStateException("Engagement is not in proposal status");
        }

        UUID uiEmployee = user.getHostUserInfo().getUiEmployee();

        EngagementProposalWithInfoRto enrichedRequest = EngagementProposalWithInfoRto.builder()
                .uiEmployee(uiEmployee)
                .condition(request.getAction())
                .isSelf(true)
                //.pkRejectionReason(request.getPkRejectionReason())
                .notes(request.getNotes())
                //.uiEngagement(uiEngagement)
                .build();

        if (request.getAction() == ProposalResponse.refused) {
            log.info("Processing engagement proposal rejection for engagement: {} and user: {}", uiEngagement, uiUser);

            EngagementProposalInfoDto schedulingInfo = getSchedulingInfo(engagement);

            enrichedRequest.setReason(request.getPkRejectionReason());
            enrichedRequest.setUiEngagement(uiEngagement);

            enrichedRequest.setUiCandidates(schedulingInfo.getUiCandidates());
            enrichedRequest.setUiResourceItem(schedulingInfo.getUiResourceItem());
            enrichedRequest.setUiCrewContract(schedulingInfo.getUiCrewContract());
            enrichedRequest.setUiHRStatus(schedulingInfo.getUiHRStatus());
        } else {
            log.info("Processing engagement proposal acceptance for engagement: {} and user: {}", uiEngagement, uiUser);
        }

        ObjectMapper mapper = new ObjectMapper(); // todo rimuovere
        try {
            String json = mapper.writeValueAsString(enrichedRequest);
            log.info("Request to CrewProxy: {}", json);
        } catch (Exception e) {
            log.error("Error serializing enriched request: {}", e.getMessage());
        }

        return crewProxy.processEngagementProposal(enrichedRequest);
    }

    private EngagementProposalInfoDto getSchedulingInfo(Engagement engagement) {
        try {
            UUID uiCandidates = engagement.getPelagoKey();
            if (uiCandidates == null) {
                throw new ServiceException("Missing candidates information for engagement", HttpStatus.BAD_REQUEST, "Unable to retrieve scheduling information");
            }

            log.debug("Fetching scheduling info for candidates: {}", uiCandidates);
            EngagementProposalInfoDto schedulingInfo = schedulingProxy.getEngagementProposalInfo(uiCandidates);
            log.debug("Retrieved scheduling info: {}", schedulingInfo);

            return schedulingInfo;

        } catch (Exception e) {
            log.error("Failed to retrieve scheduling information for engagement: {}", engagement.getPelagoKey(), e);
            throw new ServiceException("Failed to retrieve scheduling information", HttpStatus.INTERNAL_SERVER_ERROR, e, "Unable to retrieve required information for rejection");
        }
    }
}