package com.msccruises.host.app.acs;

import com.msccruises.host.app.commons.properties.CommonsProperties;
import com.msccruises.host.app.commons.properties.Environment;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import static com.msccruises.host.app.commons.error.utils.ExceptionHandlingUtils.getErrorResponse;

@Slf4j
@RestControllerAdvice
public class SecurityExceptionAdvice extends ResponseEntityExceptionHandler {
    private final Environment environment;

    public SecurityExceptionAdvice(CommonsProperties commonProperties) {
        this.environment = commonProperties.getEnvironment();
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<Object> handlerForbiddenException(AuthorizationDeniedException ex) {
        final var message = ex.getAuthorizationResult().toString();
        return getObjectResponseEntity(message, ex);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handlerForbiddenException(AccessDeniedException ex) {
        return getObjectResponseEntity(ex.getMessage(), ex);
    }

    private ResponseEntity<Object> getObjectResponseEntity(String internalMessage,
                                                           RuntimeException ex) {
        final var errorResponse = getErrorResponse(
                "Insufficient grant: Access denied A05",
                internalMessage,
                ex.getStackTrace(),
                HttpStatus.FORBIDDEN,
                null);

        final var errorMessage = internalMessage + " -> " + ex.getMessage();
        if (Environment.LOCAL.equals(environment))
            log.error(errorMessage, ex);
        else
            log.error(errorMessage);

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(errorResponse);
    }
}
