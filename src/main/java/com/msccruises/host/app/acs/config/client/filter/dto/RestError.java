package com.msccruises.host.app.acs.config.client.filter.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

import java.time.Instant;

@Getter
@Builder
@ToString
@AllArgsConstructor
public class RestError {
    private final HttpStatus errorCode;
    private final String traceId;
    private final String uri;
    private final String requestBody;
    private final String responseBody;
    private final HttpHeaders requestHeaders;
    private final HttpHeaders responseHeaders;
    private final Throwable throwable;

    @Builder.Default
    private final Instant timestamp = Instant.now();
}
