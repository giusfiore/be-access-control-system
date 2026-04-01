package com.msccruises.host.app.acs.config.client.pelago.ship_itinerary.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ItineraryDto {
    private Short id;

    private String code;

    private String season;

    private SubRegionDto subRegion;

    private UUID uiItinerary;
}
