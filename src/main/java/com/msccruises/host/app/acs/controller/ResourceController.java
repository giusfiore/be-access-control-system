package com.msccruises.host.app.acs.controller;

import com.msccruises.host.app.acs.services.resources.ResourceService;
import com.msccruises.host.app.acs.services.resources.dto.ResourceGroupDto;
import com.msccruises.host.app.acs.services.resources.dto.ResourceTemplateDto;
import com.msccruises.host.app.acs.services.resources.rto.ResourceGroupRto;
import com.msccruises.host.app.commons.controller.ResponseAwareController;
import com.msccruises.host.app.commons.error.ServiceException;
import com.msccruises.host.app.commons.response.MultipleItemsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Validator;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/resources")
public class ResourceController extends ResponseAwareController {
    private final ResourceService resourceService;
    private final Validator validator;

    @RolesAllowed("resources_view")
    @GetMapping
    @Operation(summary = "Get the resources map", description = "Provide the complete list of all resources")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "The List of all scopes",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ResourcesResponse.class))})
    })
    public ResponseEntity<MultipleItemsResponse<ResourceGroupDto>> getResourceGroup() {
        return ok(resourceService.getAll());
    }

    @RolesAllowed("resources_view")
    @GetMapping("/templates")
    @Operation(summary = "Get the template of the resourceMap resources map", description = "Provide the complete list of all resources")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "The List of all scopes",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ResourcesTemplateResponse.class))})
    })
    public ResponseEntity<MultipleItemsResponse<ResourceTemplateDto>> getResourceGroupTemplate() {
        return ok(resourceService.getTemplates());
    }

    @RolesAllowed("resources_edit")
    @PostMapping
    @Operation(summary = "Update the resource Map")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "The List of all scopes",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ResourcesTemplateResponse.class))})
    })
    public ResponseEntity<MultipleItemsResponse<ResourceGroupDto>> setResourceGroup(
            @RequestBody List<ResourceGroupRto> resources) {
        final var violations = resources
                .stream()
                .flatMap(r -> validator.validate(r).stream())
                .toList();

        if (!violations.isEmpty()) {
            final var message = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));

            throw new ServiceException("Invalid resources on updateResources api", HttpStatus.BAD_REQUEST, message);
        }

        return ok(resourceService.updateResources(resources));
    }

    private static class ResourcesResponse extends MultipleItemsResponse<ResourceGroupDto> {
    }

    private static class ResourcesTemplateResponse extends MultipleItemsResponse<ResourceTemplateDto> {
    }
}
