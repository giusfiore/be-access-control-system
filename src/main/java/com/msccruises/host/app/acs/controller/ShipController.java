package com.msccruises.host.app.acs.controller;

import com.msccruises.host.app.acs.services.users.location.UserLocationService;
import com.msccruises.host.app.acs.services.users.location.dto.UserLocationInfo;
import com.msccruises.host.app.commons.controller.ResponseAwareController;
import com.msccruises.host.app.commons.response.SingleItemResponse;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@AllArgsConstructor
@RequestMapping(produces = MediaType.APPLICATION_JSON_VALUE, path = "/ship")
@Tag(name = "Ship", description = "API endpoints to get information of a Ship")
public class ShipController extends ResponseAwareController {
    private final UserLocationService locationService;

    @RolesAllowed("ship_view")
    @Operation(summary = "Get the location of authenticate user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found the location",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ShipResponse.class))})})
    @GetMapping("/locations")
    public ResponseEntity<SingleItemResponse<UserLocationInfo>> getShipLocation() {
        final var uiBusinessUnit = AuthenticatedUserInfo.getUiBusinessUnit();
        final var uiUser = AuthenticatedUserInfo.getUiUser();

        return ok(locationService.getUserLocation(uiBusinessUnit, uiUser));
    }

    private static class ShipResponse extends SingleItemResponse<UserLocationInfo> {
    }
}
