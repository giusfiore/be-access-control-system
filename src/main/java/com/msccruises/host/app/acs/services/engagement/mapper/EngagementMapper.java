package com.msccruises.host.app.acs.services.engagement.mapper;

import com.msccruises.host.app.acs.config.client.pelago.accounting.dto.FssResponseItemDto;
import com.msccruises.host.app.acs.config.client.pelago.ship_itinerary.dto.PortInfoDto;
import com.msccruises.host.app.acs.entities.user.host.engagement.Engagement;
import com.msccruises.host.app.acs.entities.user.host.engagement.FlowReasonChange;
import com.msccruises.host.app.acs.entities.user.host.engagement.FlowReasonCluster;
import com.msccruises.host.app.acs.services.engagement.dto.*;
import com.msccruises.host.app.acs.services.engagement.impl.FlowReasonService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

@Mapper(componentModel = "spring")
public abstract class EngagementMapper {

    @Autowired
    protected FlowReasonService flowReasonService;

    @Mapping(target = "uiEngagement", source = "engagement.pelagoKey")
    @Mapping(target = "embarkationDate", source = "engagement.checkIn", qualifiedByName = "toInstant")
    @Mapping(target = "disembarkationDate", expression = "java(resolveDisembarkationDate(engagement, engagementType))")
    @Mapping(target = "ship.uiShip", source = "engagement.uiShip")
    @Mapping(target = "ship.name", source = "engagement.shipName")
    @Mapping(target = "jobRole", source = "engagement.position.jobName")
    @Mapping(target = "rank", source = "engagement.rankDescription")
    @Mapping(target = "department", source = "engagement.position.departmentName")
    @Mapping(target = "subDepartment", source = "engagement.position.subDepartmentName")
    @Mapping(target = "signInPort", source = "signInPortInfo")
    @Mapping(target = "signOutPort", source = "signOutPortInfo")
    @Mapping(target = "uiIpm", source = "engagement.uiIpm")
    @Mapping(target = "contractPdf", source = "engagement.contractUiFile")
    @Mapping(target = "disembarkationLetterPdf", source = "engagement.disembarkationLetterUiFile")
    @Mapping(target = "estimatedDisembarkationDate", expression = "java(engagementType != EngagementType.PAST)")
    @Mapping(target = "monthYearOnlyDisembarkation", expression = "java(isMonthYearOnly(engagement, engagementType))")
    public abstract EngagementDetailDto toEngagementDetailDto(Engagement engagement,
                                                              PortInfoDto signInPortInfo,
                                                              PortInfoDto signOutPortInfo,
                                                              EngagementType engagementType);

    public EngagementDto toEngagementDto(Engagement engagement, EngagementType engagementType) {
        EngagementDto dto = mapToEngagementDtoBase(engagement);
        dto.setDisembarkationDate(resolveDisembarkationDate(engagement, engagementType));
        dto.setMonthYearOnlyDisembarkation(isMonthYearOnly(engagement, engagementType));
        return dto;
    }

    @Mapping(target = "uiPort", source = "uiPort")
    @Mapping(target = "description", source = "description")
    public abstract PortInfo toPortInfo(PortInfoDto portInfoDto);

    public abstract FileResponseDto toFileResponse(FssResponseItemDto fssResponseItemDto);

    @Mapping(target = "uiEngagement", source = "pelagoKey")
    @Mapping(target = "embarkationDate", source = "checkIn", qualifiedByName = "toInstant")
    @Mapping(target = "disembarkationDate", ignore = true)
    @Mapping(target = "ship.uiShip", source = "uiShip")
    @Mapping(target = "ship.name", source = "shipName")
    @Mapping(target = "jobRole", source = "position.jobName")
    @Mapping(target = "rank", source = "rankDescription")
    @Mapping(target = "monthYearOnlyDisembarkation", ignore = true)
    protected abstract EngagementDto mapToEngagementDtoBase(Engagement engagement);

    @Named("toInstant")
    protected Instant toInstant(LocalDate date) {
        return date == null ? null : date.atStartOfDay(ZoneOffset.UTC).toInstant();
    }




    protected Instant resolveDisembarkationDate(Engagement engagement, EngagementType engagementType) {
        return switch (engagementType) {
            case PAST -> toInstant(engagement.getCheckOut());
            case FUTURE, NEW -> null;
            case CURRENT -> resolveCurrentEngagementDate(engagement);
        };
    }


    private Instant resolveCurrentEngagementDate(Engagement engagement) {
        // Travel Request closed → check flow reason
        if (!isShowableFlowReason(engagement)) {
            return engagement.getShownCheckOut() != null
                    ? toInstant(engagement.getShownCheckOut())
                    : null;
        }

        // Travel Request NOT completed → show month/year only, managed by flag in FE
        if (!hasTravelRequestCompleted(engagement)) {
            return toInstant(engagement.getCheckOut());
        }

        // Travel Request closed with showable reason → show full date
        LocalDate date = engagement.getShownCheckOut() != null
                ? engagement.getShownCheckOut()
                : engagement.getCheckOut();
        return toInstant(date);
    }


    /**
     * Indica se mostrare solo mese/anno (senza giorno e porto).
     * Applicabile solo a CURRENT con Travel Request NON chiusa.
     */
    protected boolean isMonthYearOnly(Engagement engagement, EngagementType engagementType) {
        return engagementType == EngagementType.CURRENT
            && !hasTravelRequestCompleted(engagement);
    }


    // Travel out request è considerata chiusa se il flag hasTravelOut è true (biglietto emesso).
    private boolean hasTravelRequestCompleted(Engagement engagement) {
        return Boolean.TRUE.equals(engagement.getHasTravelOut());
    }

    private boolean isShowableFlowReason(Engagement engagement) {
        FlowReasonChange flowReasonChange = engagement.getFlowReasonChange();

        if (flowReasonChange == null) {
            // Initial state: check current flow reason cluster
            FlowReasonCluster cluster = flowReasonService.getFlowReasonType(engagement.getUiFlowOutReason());
            return cluster == FlowReasonCluster.END_OF_CONTRACT;
        }

        // Flow reason changed: apply CASE 1 / CASE 2 logic
        return switch (flowReasonChange) {
            case ALWAYS_END_OF_CONTRACT, DISMISSAL_TO_END_OF_CONTRACT -> true;
            case END_OF_CONTRACT_TO_DISMISSAL, ALWAYS_DISMISSAL -> false;
        };
    }

    // Indica se mostrare le informazioni sul porto di sbarco, sfruttando la logica di disembarkationDate.
    public boolean shouldShowPortInfo(Engagement engagement, EngagementType engagementType) {
        return switch (engagementType) {
            case PAST -> true;
            case FUTURE, NEW -> false;
            case CURRENT -> {
                if (!isShowableFlowReason(engagement)) {
                    yield false;
                }
                yield hasTravelRequestCompleted(engagement);
            }
        };
    }
}