package com.msccruises.host.app.acs.services.engagement.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.msccruises.host.app.acs.utils.ConditionalDateFormat;
import com.msccruises.host.app.acs.utils.FormattedInstantSerializer;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class EngagementDetailDto {
    private UUID uiEngagement;
    @JsonSerialize(using = FormattedInstantSerializer.class)
    private Instant embarkationDate;
    @ConditionalDateFormat(monthYearOnlyField = "monthYearOnlyDisembarkation")
    private Instant disembarkationDate;
    private PortInfo signInPort;
    private PortInfo signOutPort;
    private ShipInfo ship;
    private String jobRole;
    private String rank;
    private String department;
    private String subDepartment;
    private UUID uiIpm;
    private UUID contractPdf;
    private UUID disembarkationLetterPdf;
    private boolean estimatedDisembarkationDate;
    private boolean monthYearOnlyDisembarkation;
}
