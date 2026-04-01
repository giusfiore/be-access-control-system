package com.msccruises.host.app.acs.controller;

import com.msccruises.host.app.acs.services.scopes.ScopeService;
import com.msccruises.host.app.acs.services.scopes.dto.ScopeDto;
import com.msccruises.host.app.commons.controller.ResponseAwareController;
import com.msccruises.host.app.commons.response.MultipleItemsResponse;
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
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/scopes")
public class ScopeController extends ResponseAwareController {
    private final ScopeService scopeService;

    @RolesAllowed("scopes_view")
    @GetMapping
    @Operation(summary = "Get All Scopes", description = """
            Provide the complete list of all scope for a specific business unit.</BR>
            Use the Authentication to determine the businessUnit""")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "The List of all scopes",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ScopesResponse.class))})
    })
    public ResponseEntity<MultipleItemsResponse<ScopeDto>> getResourceGroup() {
        return ok(scopeService.getAllScopes());
    }

    private static class ScopesResponse extends MultipleItemsResponse<ScopeDto> {
    }
}
