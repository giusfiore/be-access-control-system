package com.msccruises.host.app.acs.controller;

import com.msccruises.host.app.acs.services.engagement.EngagementService;
import com.msccruises.host.app.acs.services.engagement.dto.*;
import com.msccruises.host.app.acs.services.engagement.rto.EngagementProposalResponseRto;
import com.msccruises.host.app.commons.controller.ResponseAwareController;
import com.msccruises.host.app.commons.error.ServiceException;
import com.msccruises.host.app.commons.response.ErrorResponse;
import com.msccruises.host.app.commons.response.SingleItemResponse;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.RolesAllowed;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping({"/engagements"})
public class EngagementControllerV2 extends ResponseAwareController {

    private static final String CONTENT_DISPOSITION_VALUE = "attachment; filename=%s";

    private final EngagementService engagementService;

    /**
     * Utility method to resolve user UUID from path variable
     * In this version supports only "self" keyword for authenticated user
     */
    private UUID getUiUserFromPathVariable(String user) {
        if ("self".equalsIgnoreCase(user))
            return AuthenticatedUserInfo.getUiUser();
        else
            throw new ServiceException("User does not have permission on other user engagements", HttpStatus.FORBIDDEN, "client message");
    }

    @RolesAllowed("engagements_view")
    @GetMapping("/users/{ui-user}")
    @Operation(summary = "Get Engagements", description = "Retrieve the list of engagements for a specific user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Engagements retrieved successfully",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = GetEngagementsResponse.class))}),
            @ApiResponse(responseCode = "400", description = "Bad request",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))}),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))})
    })
    public ResponseEntity<SingleItemResponse<EngagementResponseDto>> getEngagements(
            @Parameter(description = "User ID to retrieve engagements for. Use 'self' to retrieve engagements for the authenticated user.", example = "self")
            @PathVariable(name = "ui-user") String user) {
        final var uiUser = getUiUserFromPathVariable(user);
        log.info("Fetching engagements for user: {}", uiUser);
        final var response = engagementService.getEngagements();
        log.info("Engagements retrieved successfully for user: {}", uiUser);
        return ok(response);
    }

    private static class GetEngagementsResponse extends SingleItemResponse<EngagementResponseDto> {}

    @RolesAllowed("engagements_view")
    @GetMapping("/users/{ui-user}/{uiEngagement}")
    @Operation(summary = "Get Single Engagement", description = "Retrieve details of a single engagement for a specific user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Engagement retrieved successfully",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = GetEngagementResponse.class))}),
            @ApiResponse(responseCode = "404", description = "Engagement not found",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))}),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))})
    })
    public ResponseEntity<SingleItemResponse<EngagementDetailDto>> getEngagement(
            @Parameter(description = "User ID that owns the engagement. Use 'self' for the authenticated user.", example = "self")
            @PathVariable(name = "ui-user") String user,
            @Parameter(description = "Engagement ID to retrieve", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable UUID uiEngagement) {
        final var uiUser = getUiUserFromPathVariable(user);
        log.info("Fetching engagement with ID: {} for user: {}", uiEngagement, uiUser);
        final var response = engagementService.getEngagement(uiEngagement);
        log.info("Engagement retrieved successfully.");
        return ok(response);
    }
    private static class GetEngagementResponse extends SingleItemResponse<EngagementDetailDto> {}

    @RolesAllowed("engagements_edit")
    @PostMapping("/users/{ui-user}/proposals/{uiEngagement}")
    @Operation(summary = "Accept or Reject Engagement Proposal",
            description = "Accept or reject an engagement proposal for a specific user. If rejecting, a reason must be provided. Request timeout: 60 seconds.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Engagement proposal response processed successfully",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = RespondToEngagementProposalResponse.class))}),
            @ApiResponse(responseCode = "400", description = "Bad request - Invalid proposal response",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))}),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))}),
            @ApiResponse(responseCode = "404", description = "Engagement proposal not found",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))}),
            @ApiResponse(responseCode = "409", description = "Engagement proposal already processed",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))}),
            @ApiResponse(responseCode = "408", description = "Request timeout",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))})
    })
    public ResponseEntity<SingleItemResponse<EngagementProposalResponseDto>> respondToEngagementProposal(
            @Parameter(description = "User ID that owns the engagement proposal. Use 'self' for the authenticated user.", example = "self")
            @PathVariable(name = "ui-user") String user,
            @Parameter(description = "Engagement ID to respond to", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable UUID uiEngagement,
            @Valid @RequestBody EngagementProposalResponseRto request) {
        final var uiUser = getUiUserFromPathVariable(user);
        log.info("Processing engagement proposal response for engagement ID: {} and user: {} with action: {}",
                uiEngagement, uiUser, request.getAction());

        try {
            final var response = engagementService.respondToEngagementProposal(uiUser, uiEngagement, request);
            log.info("Engagement proposal response processed successfully for engagement ID: {} and user: {}", uiEngagement, uiUser);
            return ok(response);
        } catch (Exception e) {
            log.error("Error processing engagement proposal response for engagement ID: {} and user: {}", uiEngagement, uiUser, e);
            throw e;
        }
    }

    private static class RespondToEngagementProposalResponse extends SingleItemResponse<EngagementProposalResponseDto> {}

    @RolesAllowed("engagements_view")
    @GetMapping("/users/{ui-user}/{uiEngagement}/contract/{uiContract}")
    @Operation(summary = "Download Contract File", description = "Download the contract file for a specific engagement and user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the contract file",
                    content = {@Content(mediaType = MediaType.APPLICATION_PDF_VALUE)}),
            @ApiResponse(responseCode = "404", description = "The contract file was not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "UUID is not valid",
                    content = {@Content(schema = @Schema(implementation = ErrorResponse.class))}),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions",
                    content = {@Content(schema = @Schema(implementation = ErrorResponse.class))})
    })
    public ResponseEntity<StreamingResponseBody> downloadContractFile(
            @Parameter(description = "User ID that owns the engagement. Use 'self' for the authenticated user.", example = "self")
            @PathVariable(name = "ui-user") String user,
            @Parameter(description = "Engagement ID", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable UUID uiEngagement,
            @Parameter(description = "Contract ID", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable UUID uiContract,
            HttpServletResponse response) {
        final var uiUser = getUiUserFromPathVariable(user);
        log.info("Downloading contract file with ID: {} for user: {} and engagement: {}", uiContract, uiUser, uiEngagement);
        final var fileResponseDto = engagementService.downloadContractFile(uiContract);
        log.info("Contract file downloaded successfully.");
        return writeAssetOutputRecord(response, fileResponseDto);
    }

    @RolesAllowed("engagements_view")
    @GetMapping("/users/{ui-user}/{uiEngagement}/disembarkation-letter/{uiDisembarkationLetter}")
    @Operation(summary = "Download Disembarkation Letter File", description = "Download the disembarkation letter file for a specific engagement and user.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the disembarkation letter file",
                    content = {@Content(mediaType = MediaType.APPLICATION_PDF_VALUE)}),
            @ApiResponse(responseCode = "404", description = "The disembarkation letter file was not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "UUID is not valid",
                    content = {@Content(schema = @Schema(implementation = ErrorResponse.class))}),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions",
                    content = {@Content(schema = @Schema(implementation = ErrorResponse.class))})
    })
    public ResponseEntity<StreamingResponseBody> downloadDisembarkationLetterFile(
            @Parameter(description = "User ID that owns the engagement. Use 'self' for the authenticated user.", example = "self")
            @PathVariable(name = "ui-user") String user,
            @Parameter(description = "Engagement ID", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable UUID uiEngagement,
            @Parameter(description = "Disembarkation Letter ID", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable UUID uiDisembarkationLetter,
            HttpServletResponse response) {
        final var uiUser = getUiUserFromPathVariable(user);
        log.info("Downloading disembarkation letter file with ID: {} for user: {} and engagement: {}",
                uiDisembarkationLetter, uiUser, uiEngagement);
        final var fileResponseDto = engagementService.downloadDisembarkationLetterFile(uiDisembarkationLetter);
        log.info("Disembarkation letter file downloaded successfully.");
        return writeAssetOutputRecord(response, fileResponseDto);
    }

    private static ResponseEntity<StreamingResponseBody> writeAssetOutputRecord(HttpServletResponse response, FileResponseDto fileResponseDto) {
        final var data = fileResponseDto.getBase64();

        final StreamingResponseBody stream = responseStream -> responseStream.write(data);

        final var contentDispositionValue = String.format(CONTENT_DISPOSITION_VALUE, fileResponseDto.getUiFile().toString());

        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, contentDispositionValue);

        final var mediaType = MediaType.parseMediaType(fileResponseDto.getContentType());

        return ResponseEntity.ok()
                .contentType(mediaType)
                .body(stream);
    }
}