package com.msccruises.host.app.acs.controller;

import com.msccruises.host.app.acs.services.organization.OrganizationService;
import com.msccruises.host.app.acs.services.organization.dto.OrganizationDto;
import com.msccruises.host.app.commons.controller.ResponseAwareController;
import com.msccruises.host.app.commons.response.MultipleItemsResponse;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.RolesAllowed;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/organizations")
public class OrganizationsController extends ResponseAwareController {
    private final OrganizationService organizationService;

    @GetMapping
    @RolesAllowed("organizations_view")
    @Operation(summary = "Get the Organization tree", description = """
            Provide the Tree of the organization for a specific business unit.</BR>
            Use the Authentication to determine the businessUnit""")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "The List of all scopes",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = OrganizationResponse.class))})
    })
    public ResponseEntity<MultipleItemsResponse<OrganizationDto>> getOrganizations(
            @RequestParam(value = "ui-business-unit", required = false) UUID uiBusinessUnit) {
        if (uiBusinessUnit == null)
            uiBusinessUnit = AuthenticatedUserInfo.getUiBusinessUnit();
        return ok(organizationService.findAllDto(uiBusinessUnit));
    }

    private static class OrganizationResponse extends MultipleItemsResponse<OrganizationDto> {
    }
}
