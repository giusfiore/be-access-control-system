package com.msccruises.host.app.acs.security.authentication.imp;

import com.msccruises.host.app.acs.entities.user.host.engagement.EngagementStatus;
import com.msccruises.host.app.acs.security.provider.token.utils.LocalDateAdapter;
import com.nimbusds.jose.shaded.gson.annotations.JsonAdapter;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
public class HostEngagement {
    private UUID uiShip;
    private String shipName;
    private EngagementStatus status;
    @JsonAdapter(LocalDateAdapter.class)
    private LocalDate checkOut;
    @JsonAdapter(LocalDateAdapter.class)
    private LocalDate checkIn;
}
