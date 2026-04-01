package com.msccruises.host.app.acs.controller;

import com.msccruises.host.app.acs.services.account.AccountCreationRequest;
import com.msccruises.host.app.acs.services.account.AccountService;
import com.msccruises.host.app.commons.controller.ResponseAwareController;
import com.msccruises.host.app.commons.error.ServiceException;
import com.msccruises.host.app.commons.response.ErrorResponse;
import com.msccruises.host.app.commons.response.SingleItemResponse;
import com.msccruises.host.app.commons.utils.TracingUtils;
import com.msccruises.host.app.metrics.service.MonitoringService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.time.LocalDate;

import static com.msccruises.host.app.commons.utils.TracingUtils.getTraceId;
import static org.apache.commons.lang3.exception.ExceptionUtils.getStackTrace;

@Slf4j
@RestController
@RequestMapping("/accounts")
public class AccountController extends ResponseAwareController {
    public static final String ACCOUNT_CREATION = "## ACCOUNT_CREATION ";

    private final AccountService accountService;
    private final MonitoringService monitoringService;

    public AccountController(AccountService accountService,
                             MonitoringService monitoringService) {

        this.accountService = accountService;
        this.monitoringService = monitoringService;
    }

    @PostMapping(path = "/create")
    @Operation(summary = "Create an identity", description = "try to create the user identity starting from some information provided in the request")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "continue: the request was successful but we need more information",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))}),
            @ApiResponse(responseCode = "200", description = "Successfully processed the entity (that means user created or password reset sent)",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AccountCreationResponse.class))}),
            @ApiResponse(responseCode = "422", description = "The information provided are not valid",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "The system cannot communicate with the external service",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "412", description = "The account exist but is in a status that cannot be processed",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))
                    })})
    public ResponseEntity<SingleItemResponse<String>> create(@Valid @RequestBody AccountCreationRequest request) {

        log.info(ACCOUNT_CREATION + "process started from unauthenticated client. {}", request);

        try {
            final var result = accountService.createFromUnauthenticatedUser(request);

            log.info(ACCOUNT_CREATION + "process completed successfully: {}", result);

            handleSuccess(request, result.getMessage());
            return ok(result.getMessage());
        } catch (ServiceException e) {
            if (!e.getStatus().is2xxSuccessful()) {
                log.warn(ACCOUNT_CREATION + "process failed with handled exception. with error: ", e);
                handleError(request, e.getClientMessage(), e, e.getStatus().value());
                throw e;
            }

            log.info(ACCOUNT_CREATION + "process needs verification code. with client message: {}", e.getMessage());
            handleContinue(request, e.getClientMessage());

            final var status = e.getStatus();
            final var response = new SingleItemResponse<>(
                    TracingUtils.getTraceId(),
                    e.getClientMessage());

            return ResponseEntity
                    .status(status)
                    .body(response);
        } catch (Exception e) {
            log.error(ACCOUNT_CREATION + "process failed with  NOT handled exception. with error: ", e);
            final var message = "Unexpected error occurred. " + e.getMessage();
            final var clientMessage = "Unexpected error occurred. Please contact the administrator. (Cg011)";
            handleError(request, clientMessage, e, 500);
            throw new ServiceException(message, HttpStatus.INTERNAL_SERVER_ERROR, e, clientMessage);
        }
    }

    private void handleError(@NonNull AccountCreationRequest request, String clientMessage, @NonNull Throwable throwable, int code) {
        final var accountCreationResult = new AccountCreationResult(
                "ERROR",
                request.getEmployeeId(),
                request.getDateOfBirth(),
                request.getVerificationCode(),
                clientMessage,
                getTraceId(),
                throwable.getMessage(),
                getStackTrace(throwable),
                code);
        handle(accountCreationResult);
    }

    private void handleContinue(@NonNull AccountCreationRequest request, String clientMessage) {
        final var accountCreationResult = new AccountCreationResult(
                "CONTINUE",
                request.getEmployeeId(),
                request.getDateOfBirth(),
                request.getVerificationCode(),
                clientMessage,
                getTraceId(),
                null,
                null,
                201);
        handle(accountCreationResult);
    }

    public void handleSuccess(
            @NonNull AccountCreationRequest request,
            String message) {
        final var accountCreationResult = new AccountCreationResult(
                "SUCCESS",
                request.getEmployeeId(),
                request.getDateOfBirth(),
                request.getVerificationCode(),
                message,
                getTraceId(),
                null,
                null,
                200);
        handle(accountCreationResult);
    }

    private void handle(@Valid AccountCreationResult accountCreationResult) {
        try {
            monitoringService.monitorEvent("accountCreation", accountCreationResult);
        } catch (Exception e) {
            log.error("Error saving account creation result to mongoDB: {}", e.getMessage());
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AccountCreationResult {
        private String status;
        private Integer employeeId;
        private LocalDate dateOfBirth;
        private Integer verificationCode;
        private String message;
        private String traceId;
        private String throwableMessage;
        private String throwableStackTrace;
        private Integer httpStatusCode;
        private Instant timestamp;

        public AccountCreationResult(String status,
                                     Integer employeeId,
                                     LocalDate dateOfBirth,
                                     Integer verificationCode,
                                     String message,
                                     String traceId,
                                     String throwableMessage,
                                     String throwableStackTrace,
                                     Integer httpStatusCode) {
            this.status = status;
            this.employeeId = employeeId;
            this.dateOfBirth = dateOfBirth;
            this.verificationCode = verificationCode;
            this.message = message;
            this.traceId = traceId;
            this.throwableMessage = throwableMessage;
            this.throwableStackTrace = throwableStackTrace;
            this.httpStatusCode = httpStatusCode;
            this.timestamp = Instant.now();
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class AccountCreationResponse extends SingleItemResponse<String> {
    }
}
