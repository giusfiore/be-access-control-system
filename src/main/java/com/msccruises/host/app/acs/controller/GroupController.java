package com.msccruises.host.app.acs.controller;

import com.msccruises.host.app.acs.services.groups.GroupService;
import com.msccruises.host.app.acs.services.groups.dto.GroupDto;
import com.msccruises.host.app.acs.services.groups.dto.GroupIdentityDto;
import com.msccruises.host.app.acs.services.groups.rto.GroupRto;
import com.msccruises.host.app.acs.services.groups.rto.ValidationGroups;
import com.msccruises.host.app.commons.controller.ResponseAwareController;
import com.msccruises.host.app.commons.response.ErrorResponse;
import com.msccruises.host.app.commons.response.MultipleItemsResponse;
import com.msccruises.host.app.commons.response.PagedResponse;
import com.msccruises.host.app.commons.response.VoidItemResponse;
import com.msccruises.host.app.commons.utils.PagingUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/groups")
public class GroupController extends ResponseAwareController {
    private final GroupService groupService;

    @RolesAllowed("groups_view")
    @GetMapping
    @Operation(summary = "Search users")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "Group retrieved successfully",
                    content = @Content(
                            schema = @Schema(oneOf = CompleteSearchResponse.class))),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Group not found",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))}),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<PagedResponse<GroupDto>> getGroups(
            @Parameter(description = "Text used to look for entity by full-text search</BR>" +
                                     "the search will be performed on the field name and description", example = "mis")
            @RequestParam(required = false) String text,

            @Parameter(description = "Used to get a specific group", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @RequestParam(name = "ui-group", required = false) List<UUID> uiGroups,

            @Parameter(description = "Used to get a specific group", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @RequestParam(name = "deleted", required = false, defaultValue = "false") Boolean deleted,

            @Parameter(description = "The field that should be entity for the sort</BR>" +
                                     "Direction can be specified adding ,{direction}. allowed directions: ASC,DESC", example = "publicationDate,DESC")
            @RequestParam(required = false) List<String> order,

            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return ok(groupService.search(uiGroups, deleted, text, PagingUtils.getPageRequest(page, size, order)));
    }

    @RolesAllowed("groups_view")
    @GetMapping("/names")
    @Operation(summary = "Get group names users")
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Group retrieved successfully",
                    content = @Content(
                            schema = @Schema(oneOf = AllGroupResponse.class))),
            @ApiResponse(
                    responseCode = "400",
                    description = "Bad request",
                    content = {@Content(
                            schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<MultipleItemsResponse<GroupIdentityDto>> getGroupsName() {
        return ok(groupService.getAll());
    }

    @RolesAllowed("groups_edit")
    @PostMapping
    @Operation(summary = "Create a Group")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "Group Correctly created",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> createGroup(
            @Parameter(description = "The information needed in order to create a group")
            @Validated(ValidationGroups.Create.class) @RequestBody GroupRto groupRto) {
        groupService.create(groupRto);
        return ok();
    }

    @RolesAllowed("groups_delete")
    @DeleteMapping("/{uiGroup}")
    @Operation(summary = "Delete a Group")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "Group Correctly created",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> deleteGroup(
            @Parameter(description = "The id of the group", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable UUID uiGroup) {
        groupService.delete(uiGroup);
        return ok();
    }

    @RolesAllowed("groups_edit")
    @PatchMapping("/{uiGroup}")
    @Operation(summary = "Update a group")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "Group correctly updated",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> patchGroup(
            @Parameter(description = "The id of the group", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable UUID uiGroup,

            @Parameter(description = "The information needed in order to update a group")
            @Valid @RequestBody GroupRto groupRto) {
        groupService.patch(uiGroup, groupRto);
        return ok();
    }

    @RolesAllowed("groups_edit")
    @PutMapping("/{uiGroup}/users")
    @Operation(summary = "Add users to the group", description = "Add a list of users to a specific group")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "User Correctly added to the group",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> addUsers(
            @Parameter(description = "Used to get a specific group", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable UUID uiGroup,

            @Parameter(description = "List of users to add to the group")
            @RequestBody Set<UUID> uiUsers) {

        groupService.addMember(uiGroup, uiUsers);
        return ok();
    }

    @RolesAllowed("groups_edit")
    @DeleteMapping("/{uiGroup}/users")
    @Operation(summary = "Remove users to the group", description = "Remove a list of entity in a specific group")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "User Correctly added to the group",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> removeUsers(
            @Parameter(description = "Used to get a specific group", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable UUID uiGroup,

            @Parameter(description = "List of users to remove from the group")
            @RequestBody Set<@NotNull(message = "Please null values are not admitted") UUID> uiUsers) {

        groupService.removeMember(uiGroup, uiUsers);
        return ok();
    }

    private static class CompleteSearchResponse extends PagedResponse<GroupDto> {
    }

    private static class AllGroupResponse extends MultipleItemsResponse<GroupIdentityDto> {
    }
}
