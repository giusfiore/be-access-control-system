package com.msccruises.host.app.acs.services.trigger.dto;

import lombok.*;

@Setter
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class HostAppStatus {
    private String status;
    private String message;

    public static HostAppStatus propagated() {
        return new HostAppStatus("PROPAGATED", "The user is correctly propagated in host app BE");
    }

    public static HostAppStatus notPropagated() {
        return new HostAppStatus("NOT_PROPAGATED", "The user is not propagated in host app. Can be Propagated");
    }
}

