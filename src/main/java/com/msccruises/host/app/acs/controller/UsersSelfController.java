package com.msccruises.host.app.acs.controller;

import com.msccruises.host.app.acs.config.client.pelago.crew.CrewProxy;
import com.msccruises.host.app.acs.config.client.pelago.crew.dto.AvailabilityDto;
import com.msccruises.host.app.acs.config.client.pelago.crew.dto.AvailabilitySetDto;
import com.msccruises.host.app.acs.config.client.pelago.crew.dto.SetAvailabilityRto;
import com.msccruises.host.app.acs.services.engagement.dto.PersonalInfoUpdateDto;
import com.msccruises.host.app.acs.services.engagement.dto.PersonalInfoUpdateResultDto;
import com.msccruises.host.app.acs.services.users.UserSelfGrantsService;
import com.msccruises.host.app.acs.services.users.UserSelfService;
import com.msccruises.host.app.acs.services.users.dto.grant.ScopedResourceDto;
import com.msccruises.host.app.acs.services.users.dto.user.SelfUserDto;
import com.msccruises.host.app.commons.controller.ResponseAwareController;
import com.msccruises.host.app.commons.response.ErrorResponse;
import com.msccruises.host.app.commons.response.MultipleItemsResponse;
import com.msccruises.host.app.commons.response.SingleItemResponse;
import com.msccruises.host.app.commons.response.VoidItemResponse;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.UUID;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/users/self")
public class UsersSelfController extends ResponseAwareController {
    private final UserSelfService selfService;
    private final UserSelfGrantsService selfGrantsService;
    private final CrewProxy crewProxy;

    @GetMapping("/grants")
    @Operation(summary = "Get User Grants", description = """
            Provide the complete list of all grants of a specific entity. use the Authentication determine to get the entity.</BR>
            The uiScope must be used in the downstream requests to determine for which context the entity is asking a resource.</BR>
            The uiScope must be provided with a custom header: <B>x-scope-context</B>""")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User information found and grants map processed",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = GrantsResponse.class))})
    })
    public ResponseEntity<MultipleItemsResponse<ScopedResourceDto>> getUserGrant() {
        return ok(selfGrantsService.getGrants());
    }

    private static class GrantsResponse extends MultipleItemsResponse<ScopedResourceDto> {
    }

    @Operation(summary = "Get the information of the user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Found information of the user",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UserResponse.class))})})
    @GetMapping("/info")
    public ResponseEntity<SingleItemResponse<SelfUserDto>> getUserInfo(
            @RequestParam(name = "start-session", required = false, defaultValue = "false") Boolean startSession) {
        final var userInfo = selfService.getUserInfo(startSession);
        return ok(userInfo);
    }

    @Operation(summary = "Get the availability")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Get information about the availability",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AvailabilityResponse.class))})})
    @GetMapping("/availability")
    public ResponseEntity<SingleItemResponse<AvailabilityDto>> getAvailability() {
        final var uiEmployee = AuthenticatedUserInfo.getHostPrincipal().getUiEmployee();
        final var response = crewProxy
                .verifySelfAvailability(uiEmployee, LocalDate.now())
                .getResult();

        if (!response.getConstraints().isEditable()) {
            response.setAlreadySeen(true);
            return ok(response);
        }

        final var uiUser = AuthenticatedUserInfo.getUiUser();
        final var pelagoActual = response.getActual();
        final var pelagoLowerBound = response.getConstraints().getLowerBound();

        final var alreadySeen = selfService.alreadySeen(uiUser, pelagoActual, pelagoLowerBound);
        response.setAlreadySeen(alreadySeen);

        return ok(response);
    }

    @Operation(summary = "Update the availability")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Update the availability on pelago",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AvailabilitySetResponse.class))})})
    @PostMapping("/availability")
    public ResponseEntity<SingleItemResponse<AvailabilitySetDto>> setAvailability(
            @RequestBody @Valid SetAvailabilityRto request) {
        final var uiEmployee = AuthenticatedUserInfo.getHostPrincipal().getUiEmployee();

        final var response = crewProxy.manageSelfAvailability(uiEmployee, request);

        return ResponseEntity.ok(response);
    }

    @ApiResponse(responseCode = "200", description = "Upload the image of the user")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SingleItemResponse<UUID>> uploadImage(
            @RequestParam(name = "file") MultipartFile file) {
        return ok(selfService.uploadUserPhoto(file));
    }

    @DeleteMapping(value = "")
    @Operation(summary = "Create a User", description = "Remove user okta account from the host app user group")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User deleted successfully",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = VoidItemResponse.class))}),
            @ApiResponse(responseCode = "502", description = "The system cannot communicate with the external service",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = AccountDeletionResponse.class))})
    })
    public ResponseEntity<VoidItemResponse> deleteAccount() {
        selfService.handleDeleteRequest();
        return ok();
    }



    @PostMapping("/personal-info")
    @Operation(summary = "Update Personal Information",
            description = "Update editable personal information for a specific user during engagement acceptance flow. Changes require approval.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Personal information update submitted successfully",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = PersonalInfoUpdateResponse.class))}),
            @ApiResponse(responseCode = "400", description = "Bad request - Invalid personal information data",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))}),
            @ApiResponse(responseCode = "403", description = "Forbidden - insufficient permissions",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))}),
            @ApiResponse(responseCode = "422", description = "Validation error - Personal information validation failed",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))})
    })
    public ResponseEntity<SingleItemResponse<PersonalInfoUpdateResultDto>> updatePersonalInfo(
            @Parameter(description = "User ID to update personal information for. Use 'self' for the authenticated user.", example = "self")
            @Valid @RequestBody PersonalInfoUpdateDto request) {
        final var response = selfService.updatePersonalInfo(request);
        return ok(response);
    }

    private static class UserResponse extends SingleItemResponse<SelfUserDto> {
    }

    public static class AccountDeletionResponse extends SingleItemResponse<String> {
    }

    public static class AvailabilityResponse extends SingleItemResponse<AvailabilityDto> {
    }

    public static class AvailabilitySetResponse extends SingleItemResponse<AvailabilitySetDto> {
    }

    private static class PersonalInfoUpdateResponse extends SingleItemResponse<PersonalInfoUpdateResultDto> {}


}
