package com.msccruises.host.app.acs.controller;

import com.msccruises.host.app.acs.services.sync.engagement.EngagementSyncService;
import com.msccruises.host.app.acs.services.sync.member.MemberSyncService;
import com.msccruises.host.app.acs.services.sync.metrics.MetricsSyncService;
import com.msccruises.host.app.acs.services.sync.organization.OrganizationSyncService;
import com.msccruises.host.app.acs.services.sync.token.DeviceTokenSynchronizer;
import com.msccruises.host.app.commons.controller.ResponseAwareController;
import com.msccruises.host.app.commons.response.ErrorResponse;
import com.msccruises.host.app.commons.response.VoidItemResponse;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.RolesAllowed;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import static com.msccruises.host.app.commons.utils.TracingUtils.getTraceId;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/sync")
public class SyncController extends ResponseAwareController {
    private final OrganizationSyncService organizationSyncService;
    private final EngagementSyncService engagementSyncService;
    private final MetricsSyncService metricsSyncService;
    private final DeviceTokenSynchronizer deviceTokenSynchronizer;
    private final MemberSyncService memberSyncService;

    @RolesAllowed("sync_edit")
    @GetMapping("/organizations")
    @Operation(summary = "Sync Organization", description = "Retrieve organization information from Pelago")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "202",
                    description = "Organization sync started correctly",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> syncOrganization(
            @RequestParam(value = "ui-business-unit", required = false) UUID uiBusinessUnitParam) {
        final var uiBusinessUnit = uiBusinessUnitParam == null
                ? AuthenticatedUserInfo.getUiBusinessUnit()
                : uiBusinessUnitParam;

        organizationSyncService.syncOrganization(uiBusinessUnit);
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(new VoidItemResponse(getTraceId()));
    }

    @RolesAllowed("sync_edit")
    @GetMapping("/engagements")
    @Operation(summary = "Sync Engagements", description = "Retrieve engagements information from Pelago")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "202",
                    description = "Engagements sync started correctly",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> syncEngagements() {
        engagementSyncService.syncEngagement();
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(new VoidItemResponse(getTraceId()));
    }

    @RolesAllowed("sync_edit")
    @GetMapping("/actions")
    @Operation(summary = "Sync Action")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "202",
                    description = "Action sync started correctly",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> syncActions() {
        metricsSyncService.syncActions();
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(new VoidItemResponse(getTraceId()));
    }

    @RolesAllowed("sync_edit")
    @GetMapping("/statuses")
    @Operation(summary = "Sync Statuses")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "202",
                    description = "Statuses sync started correctly",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> syncStatuses() {
        metricsSyncService.syncStatuses();
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(new VoidItemResponse(getTraceId()));
    }

    @RolesAllowed("sync_edit")
    @GetMapping("/devices")
    @Operation(summary = "Sync Devices")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "202",
                    description = "Devices sync started correctly",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> syncDevices() {
        deviceTokenSynchronizer.synkDeviceToken();
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(new VoidItemResponse(getTraceId()));
    }

    @RolesAllowed("sync_edit")
    @GetMapping("/member")
    @Operation(summary = "Sync Member")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "202",
                    description = "Member sync started correctly",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> syncMember() {
        memberSyncService.syncMembers();
        return ResponseEntity
                .status(HttpStatus.ACCEPTED)
                .body(new VoidItemResponse(getTraceId()));
    }
}
