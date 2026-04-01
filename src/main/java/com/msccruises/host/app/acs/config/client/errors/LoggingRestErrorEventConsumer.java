package com.msccruises.host.app.acs.config.client.errors;

import com.msccruises.host.app.acs.config.client.filter.dto.RestError;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Profile("!prod")
@Component
public class LoggingRestErrorEventConsumer {
    private static final String ERROR_MESSAGE_TEMPLATE =
            "Error occurred during REST call.\n" +
                    "URI: %s\n" +
                    "Status Code: %s\n" +
                    "Trace ID: %s\n" +
                    "Request Body: %s\n" +
                    "Response Body: %s\n" +
                    "Request Headers: %s\n" +
                    "Response Headers: %s";

    @EventListener
    public void handle(RestError restError) {
        final var message = formatErrorMessage(restError);
        if (restError.getThrowable() == null)
            log.error(message);
        else
            log.error(message, restError.getThrowable());
    }

    private String formatErrorMessage(RestError restError) {
        return String.format(
                ERROR_MESSAGE_TEMPLATE,
                restError.getUri(),
                restError.getErrorCode(),
                restError.getTraceId(),
                restError.getRequestBody(),
                restError.getResponseBody(),
                restError.getRequestHeaders(),
                restError.getResponseHeaders()
        );
    }
}
