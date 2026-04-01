package com.msccruises.host.app.acs.config.client.pelago.ship_itinerary.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ShipPortTimelineDto {
    private Integer id;

    private String cruiseCode;

    private LocalDate date;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime eta;

    @JsonFormat(pattern = "HH:mm")
    private LocalTime etd;

    private OperativeStatusDto operativeStatus;

    private String fkUsername;

    private LocalDateTime utcArrival;
    private LocalDateTime utcDeparture;

    private LocalDateTime utcStartOfDay;
    private LocalDateTime utcEndOfDay;

    private ZoneOffset locationOffset;

    private LocalDateTime utcUpdate;

    private String position;

    private UUID uiShip;

    private UUID uiShipPortTimeline;

    private ItineraryDto itinerary;

    private PortInfoDto port;

    private Boolean isHomePort;
}
