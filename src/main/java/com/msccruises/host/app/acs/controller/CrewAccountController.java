package com.msccruises.host.app.acs.controller;

import com.msccruises.host.app.acs.config.client.pelago.processor.dto.OktaAccountInfoRto;
import com.msccruises.host.app.acs.services.account.AccountActionRequest;
import com.msccruises.host.app.acs.services.account.AccountService;
import com.msccruises.host.app.acs.services.job.JobTriggerService;
import com.msccruises.host.app.acs.services.monitoring.AcsMonitoringService;
import com.msccruises.host.app.acs.services.trigger.AccountStatusService;
import com.msccruises.host.app.acs.services.trigger.dto.HostAppIdentityStatusDto;
import com.msccruises.host.app.commons.controller.ResponseAwareController;
import com.msccruises.host.app.commons.response.ErrorResponse;
import com.msccruises.host.app.commons.response.SingleItemResponse;
import com.msccruises.host.app.commons.response.VoidItemResponse;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/accounts/crew")
public class CrewAccountController extends ResponseAwareController {
    private final AccountStatusService accountStatusService;
    private final AccountService accountService;
    private final AcsMonitoringService monitoringService;
    private final JobTriggerService jobTriggerService;

    @RolesAllowed("accounts_view")
    @GetMapping(path = "{employeeId}") // TODO adapt swagger
    @Operation(summary = "Create an identity", description = "try to create the user identity starting from some information provided in the request")
    @ApiResponses(value = {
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
    public ResponseEntity<SingleItemResponse<HostAppIdentityStatusDto>> getStatus(
            @PathVariable Integer employeeId) {
        return ok(accountStatusService.getStatus(employeeId));
    }

    @RolesAllowed("accounts_edit")
    @PostMapping(path = "{employeeId}")
    @Operation(summary = "Create an identity or Reset Password", description = "") // TODO adapt swagger
    @ApiResponses(value = {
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
    public ResponseEntity<SingleItemResponse<String>> create(
            @PathVariable Integer employeeId) {
        final var principalType = AuthenticatedUserInfo.getPrincipalType();
        final var principalBusinessUnit = AuthenticatedUserInfo.getUiBusinessUnit();
        final var accountCreationRequest = new AccountActionRequest(principalBusinessUnit, principalType, employeeId);
        return ok(accountService.create(accountCreationRequest).getMessage());
    }

    @RolesAllowed("accounts_delete")
    @DeleteMapping("{employeeId}")
    @Operation(summary = "Delete an identity", description = "try to delete the user identity starting from some information provided in the request")
    @ApiResponses(value =
    @ApiResponse(responseCode = "200", description = "Successfully processed the entity (that means user created or password reset sent)",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE)))
    public ResponseEntity<VoidItemResponse> delete(
            @PathVariable Integer employeeId) {
        final var principalType = AuthenticatedUserInfo.getPrincipalType();
        final var principalBusinessUnit = AuthenticatedUserInfo.getUiBusinessUnit();
        final var accountDeletionRequest = new AccountActionRequest(principalBusinessUnit, principalType, employeeId);
        accountService.delete(accountDeletionRequest);
        return ok();
    }

    @RolesAllowed("accounts_edit")
    @PostMapping(path = "{employeeId}/okta")
    @Operation(summary = "Update okta idp info of a user")
    public ResponseEntity<VoidItemResponse> updateIdpInfo(@Valid @RequestBody OktaAccountInfoRto request) {
        accountService.update(request);
        monitoringService.monitorActivity(request);
        return ok();
    }

    @RolesAllowed("accounts_edit")
    @PostMapping(path = "/sync")
    @Operation(summary = "Start sync job")
    public ResponseEntity<VoidItemResponse> startSyncJob() {
        jobTriggerService
                .triggerIdpJob()
                .thenAccept(result -> {
                    if (result.isSuccess())
                        log.info("Job execution with id: {} executed successfully", result.getJobExecution().getJobId());
                    else
                        log.error("Job execution failed with exception", result.getThrowable());
                });
        return ok();
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class AccountCreationResponse extends SingleItemResponse<String> {
    }
}
