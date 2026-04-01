package com.msccruises.host.app.acs.controller;

import com.msccruises.host.app.acs.entities.settings.dto.SettingDto;
import com.msccruises.host.app.acs.entities.settings.dto.SettingRto;
import com.msccruises.host.app.acs.entities.settings.dto.UserSettingDto;
import com.msccruises.host.app.acs.entities.settings.dto.UserSettingRto;
import com.msccruises.host.app.acs.entities.settings.service.SettingService;
import com.msccruises.host.app.acs.entities.settings.service.UserSettingService;
import com.msccruises.host.app.acs.utils.AuthUtils;
import com.msccruises.host.app.commons.controller.ResponseAwareController;
import com.msccruises.host.app.commons.response.MultipleItemsResponse;
import com.msccruises.host.app.commons.response.SingleItemResponse;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.RolesAllowed;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@AllArgsConstructor
public class UserSettingsController extends ResponseAwareController {
    private final SettingService settingService;
    private final UserSettingService userSettingService;

    @RolesAllowed("settings_view")
    @GetMapping("/settings")
    @Operation(summary = "Get the Settings", description = "Provide the Settings")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "The List of all settings",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = MultipleSettingResponse.class))})
    })
    public ResponseEntity<MultipleItemsResponse<SettingDto>> getAllSettings() {
        return ok(settingService.getAllSettings());
    }

    @RolesAllowed("settings_edit")
    @PatchMapping("/settings/{key}")
    @Operation(summary = "Update the Setting", description = "Update the Setting for a specific key")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Update of the setting",
                    content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = SingleSettingResponse.class))})
    })
    public ResponseEntity<SingleItemResponse<SettingDto>> patchSetting(
            @PathVariable("key") String key,
            @RequestBody SettingRto settingRto) {
        key = key.toLowerCase();
        return ok(settingService.patchSetting(key, settingRto));
    }

    @GetMapping("/users/self/settings")
    @Operation(summary = "Get the User Settings for a user", description = "Provide the User Settings for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "The List of user settings for a specific userId",
                    content = @Content(schema = @Schema(implementation = MultipleUserSettingResponse.class)))
    })
    public ResponseEntity<MultipleItemsResponse<UserSettingDto>> getAllUserSettings() {
        return ok(userSettingService.getAllUserSettingsForUserId(AuthenticatedUserInfo.getUiUser()));
    }

    @PatchMapping("/users/self/settings")
    @Operation(summary = "Update the User Setting", description = "Update the User Setting for a specific key")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200",
                    description = "Update of the user setting",
                    content = @Content(schema = @Schema(implementation = SingleUserSettingResponse.class)))
    })
    public ResponseEntity<MultipleItemsResponse<UserSettingDto>> patchUserSetting(
            @RequestBody Set<UserSettingRto> userSettingRto) {
        return ok(userSettingService.patchUserSetting(
                AuthenticatedUserInfo.getUiUser(),
                AuthUtils.getEmployeeIdSafe(),
                userSettingRto));
    }

    private static class MultipleUserSettingResponse extends MultipleItemsResponse<UserSettingDto> {
    }

    private static class SingleUserSettingResponse extends SingleItemResponse<UserSettingDto> {
    }

    private static class MultipleSettingResponse extends MultipleItemsResponse<SettingDto> {
    }

    private static class SingleSettingResponse extends SingleItemResponse<SettingDto> {
    }

}
