package com.msccruises.host.app.acs.services.trigger.dto;

import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class HostAppIdentityStatusDto {
    private Eligibility eligibility;
    private HostAppStatus hostApp;
    private IdpStatus idp;
}
