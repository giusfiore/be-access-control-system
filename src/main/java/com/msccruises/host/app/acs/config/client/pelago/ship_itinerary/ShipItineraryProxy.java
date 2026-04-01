package com.msccruises.host.app.acs.config.client.pelago.ship_itinerary;

import com.msccruises.host.app.acs.config.client.pelago.ship_itinerary.dto.ShipItinerarySearchResponse;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;

import java.time.LocalDate;
import java.util.UUID;

public interface ShipItineraryProxy {
    @Cacheable("spt")
    @GetExchange("/search")
    ShipItinerarySearchResponse getShipPortTimeline(@RequestParam("uiShip") UUID uiShip,
                                                    @RequestParam("fromDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate fromDate,
                                                    @RequestParam("toDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate toDate);
}
