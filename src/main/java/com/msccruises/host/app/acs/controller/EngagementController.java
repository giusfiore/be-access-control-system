package com.msccruises.host.app.acs.controller;

import com.msccruises.host.app.acs.services.engagement.EngagementService;
import com.msccruises.host.app.acs.services.engagement.dto.EngagementDetailDto;
import com.msccruises.host.app.acs.services.engagement.dto.EngagementResponseDto;
import com.msccruises.host.app.acs.services.engagement.dto.FileResponseDto;
import com.msccruises.host.app.commons.controller.ResponseAwareController;
import com.msccruises.host.app.commons.response.ErrorResponse;
import com.msccruises.host.app.commons.response.SingleItemResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping({"/engagements", "/users/self/engagements"})
public class EngagementController extends ResponseAwareController {

    private static final String CONTENT_DISPOSITION_VALUE = "attachment; filename=%s";

    private final EngagementService engagementService;

    //@RolesAllowed("engagements_view")
    @GetMapping
    @Operation(summary = "Get Engagements", description = "Retrieve the list of engagements.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Engagements retrieved successfully",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = EngagementResponseDto.class))}),
            @ApiResponse(responseCode = "400", description = "Bad request",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE)})
    })
    public ResponseEntity<SingleItemResponse<EngagementResponseDto>> getEngagements() {
        log.info("Fetching engagements...");
        final var response = engagementService.getEngagements();
        log.info("Engagements retrieved successfully.");
        return ok(response);
    }

    //@RolesAllowed("engagements_view")
    @GetMapping("/{uiEngagement}")
    @Operation(summary = "Get Single Engagement", description = "Retrieve details of a single engagement.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Engagement retrieved successfully",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = EngagementDetailDto.class))}),
            @ApiResponse(responseCode = "404", description = "Engagement not found",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE)})
    })
    public ResponseEntity<SingleItemResponse<EngagementDetailDto>> getEngagement(@PathVariable UUID uiEngagement) {
        log.info("Fetching engagement with ID: {}", uiEngagement);
        final var response = engagementService.getEngagement(uiEngagement);
        log.info("Engagement retrieved successfully.");
        return ok(response);
    }

    //@RolesAllowed("engagements_view")
    @GetMapping("{uiEngagement}/contract/{uiContract}")
    @Operation(summary = "Download Contract File", description = "Download the base64 content of the contract file.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the asset",
                    content = {@Content(mediaType = MediaType.APPLICATION_PDF_VALUE)}),
            @ApiResponse(responseCode = "404", description = "The asset was not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "UUID is not valid",
                    content = {@Content(schema = @Schema(implementation = ErrorResponse.class))
                    })})
    public ResponseEntity<StreamingResponseBody> downloadContractFile(@PathVariable UUID uiContract, HttpServletResponse response) {
        log.info("Downloading contract file with ID: {}", uiContract);
        final var fileResponseDto = engagementService.downloadContractFile(uiContract);
        log.info("Contract file downloaded successfully.");
        return writeAssetOutputRecord(response, fileResponseDto);
    }

    //@RolesAllowed("engagements_view")
    @GetMapping("{uiEngagement}/disembarkation-letter/{uiDisembarkationLetter}")
    @Operation(summary = "Download Disembarkation Letter File", description = "Download the base64 content of the contract file.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the asset",
                    content = {@Content(mediaType = MediaType.APPLICATION_PDF_VALUE)}),
            @ApiResponse(responseCode = "404", description = "The asset was not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "400", description = "UUID is not valid",
                    content = {@Content(schema = @Schema(implementation = ErrorResponse.class))
                    })})
    public ResponseEntity<StreamingResponseBody> downloadDisembarkationLetterFile(@PathVariable UUID uiDisembarkationLetter, HttpServletResponse response) {
        log.info("Downloading contract file with ID: {}", uiDisembarkationLetter);
        final var fileResponseDto = engagementService.downloadDisembarkationLetterFile(uiDisembarkationLetter);
        log.info("Contract file downloaded successfully.");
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