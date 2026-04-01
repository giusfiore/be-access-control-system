package com.msccruises.host.app.acs.config.client.pelago.ship_itinerary.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class SubRegionDto {

    private RegionDto region;
    private String color;
}
