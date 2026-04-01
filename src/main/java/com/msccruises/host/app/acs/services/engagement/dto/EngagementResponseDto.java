package com.msccruises.host.app.acs.services.engagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class EngagementResponseDto {
    private List<EngagementDto> newEngagements;
    private List<EngagementDto> currentEngagement;
    private List<EngagementDto> futureEngagements;
    private List<EngagementDto> pastEngagements;
}