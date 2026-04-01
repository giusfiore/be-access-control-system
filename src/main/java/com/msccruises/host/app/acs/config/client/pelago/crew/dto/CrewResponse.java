package com.msccruises.host.app.acs.config.client.pelago.crew.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CrewResponse<T> {
    private Integer code;
    private String severity;
    private String msgCode;
    private String message;
    private String timestamp;
    private T result;
}
