package com.msccruises.host.app.acs.config.client.pelago.staging.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StagingResponse<T> {
    private T result;
    private boolean success;
    private String traceId;
    private String timestamp;
}
