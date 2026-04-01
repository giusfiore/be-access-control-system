package com.msccruises.host.app.acs.services.engagement.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.msccruises.host.app.acs.utils.ConditionalDateFormat;
import com.msccruises.host.app.acs.utils.FormattedInstantSerializer;
import lombok.Data;

import java.time.Instant;
import java.util.UUID;

@Data
public class EngagementDto {
    private UUID uiEngagement;
    @JsonSerialize(using = FormattedInstantSerializer.class)
    private Instant embarkationDate;
    @ConditionalDateFormat(monthYearOnlyField = "monthYearOnlyDisembarkation")
    private Instant disembarkationDate;
    private ShipInfo ship;
    private String jobRole;
    private String rank;
    private boolean monthYearOnlyDisembarkation;
}