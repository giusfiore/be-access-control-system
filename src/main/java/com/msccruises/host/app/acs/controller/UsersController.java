package com.msccruises.host.app.acs.controller;

import com.msccruises.host.app.acs.controller.statistics.StatisticsResult;
import com.msccruises.host.app.acs.controller.statistics.UserStatisticsService;
import com.msccruises.host.app.acs.entities.user.host.engagement.EngagementStatus;
import com.msccruises.host.app.acs.services.users.UserService;
import com.msccruises.host.app.acs.services.users.dto.MockDto;
import com.msccruises.host.app.acs.services.users.dto.user.ApplicantDto;
import com.msccruises.host.app.acs.services.users.dto.user.UserDto;
import com.msccruises.host.app.acs.services.users.dto.user.UserIdType;
import com.msccruises.host.app.commons.controller.ResponseAwareController;
import com.msccruises.host.app.commons.error.ServiceException;
import com.msccruises.host.app.commons.response.*;
import com.msccruises.host.app.commons.utils.PagingUtils;
import com.msccruises.host.app.resource.server.authentication.ClientType;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/users")
public class UsersController extends ResponseAwareController {
    private final UserService userService;
    private final UserStatisticsService userStatisticsService;

    @RolesAllowed("users_edit")
    @GetMapping("/statistics")
    @Operation(summary = "Get UserTypes", description = "Provide the statistics")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "Users statistics retrieved successfully",
                    content = @Content(
                            schema = @Schema(implementation = StatisticsResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<MultipleItemsResponse<StatisticsResult>> getStatistics(
            @RequestParam(name = "from", required = false) Instant from,

            @RequestParam(name = "to", required = false) Instant to
    ) {
        if (to == null)
            to = Instant.now();
        if (from == null)
            from = to.minusSeconds(7 * 24 * 60 * 60);

        return ok(userStatisticsService.getUserStatistics(from, to));
    }

    private static class StatisticsResponse extends SingleItemResponse<StatisticsResult> {
    }

    @RolesAllowed("users_view")
    @GetMapping("/types")
    @Operation(summary = "Get UserTypes", description = "Provide the existing User Type")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "Users Type retrieved successfully",
                    content = @Content(
                            schema = @Schema(implementation = UserTypeResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<MultipleItemsResponse<PrincipalType>> getAccountType() {
        return ok(Arrays.asList(PrincipalType.values()));
    }

    @RolesAllowed("users_view")
    @GetMapping("/applicants")
    @Operation(summary = "get applicant")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "Applicant retrieved successfully",
                    content = @Content(
                            schema = @Schema(implementation = ApplicantResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<MultipleItemsResponse<ApplicantDto>> getApplicant(
            @RequestParam(required = false) UserIdType from,
            @RequestParam(required = false, defaultValue = "false") Boolean all,
            @RequestBody Set<UUID> ids) {
        if (Boolean.TRUE.equals(all))
            return ok(userService.getAllApplicant());

        if (from == null)
            throw new ServiceException("from is required", HttpStatus.BAD_REQUEST);

        final var applicant = userService.getApplicant(
                from,
                ids == null ? Set.of() : ids);
        return ok(applicant);
    }

    @RolesAllowed("users_view")
    @GetMapping("/{ui-user}")
    @Operation(summary = "get users")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "User retrieved successfully",
                    content = @Content(
                            schema = @Schema(implementation = CompleteUsersSearchResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<PagedResponse<UserDto>> getUsers(
            @Parameter(description = "Used to get a specific entity", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable(name = "ui-user") UUID uiUser) {
        return ok(userService.search(uiUser));
    }

    @RolesAllowed("users_edit")
    @PatchMapping("/{ui-user}/activate")
    @Operation(summary = "get users")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "Activate a user",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> activateUser(
            @Parameter(description = "Used to get a specific entity", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable(name = "ui-user") UUID uiUser) {
        userService.activate(uiUser);
        return ok();
    }

    @RolesAllowed("users_edit")
    @PatchMapping("/{ui-user}/sync")
    @Operation(summary = "get users")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "Sync a user",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> syncUser(
            @Parameter(description = "Used to get a specific entity", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable(name = "ui-user") UUID uiUser) {
        userService.sync(uiUser);
        return ok();
    }

    @RolesAllowed("users_edit")
    @PatchMapping("/{ui-user}/deactivate")
    @Operation(summary = "get users")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "User retrieved successfully",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> deactivateUser(
            @Parameter(description = "Used to get a specific entity", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable(name = "ui-user") UUID uiUser) {
        userService.deactivate(uiUser);
        return ok();
    }

    @RolesAllowed("users_edit")
    @PostMapping("/{ui-user}/mock")
    @Operation(summary = "Mock a user users")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "User mocked successfully",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<SingleItemResponse<MockDto>> mockUser(
            @Parameter(description = "Used to get a specific entity", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable(name = "ui-user") UUID uiUser,

            @RequestBody MockingRto mockingRequest) {

        final var employeeId = mockingRequest.getEmployeeId();
        final var duration = mockingRequest.getDuration();

        return ok(userService.mock(uiUser, employeeId, duration));
    }

    @RolesAllowed("users_edit")
    @DeleteMapping("/{ui-user}/mock")
    @Operation(summary = "Unmock a user users")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "User retrieved successfully",
                    content = @Content(
                            schema = @Schema(implementation = VoidItemResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<VoidItemResponse> unmockUser(
            @Parameter(description = "User to be unmocked", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @PathVariable(name = "ui-user") UUID uiUser) {
        userService.unmock(uiUser);
        return ok();
    }

    @Getter
    @Setter
    @NoArgsConstructor
    public static class MockingRto {
        @NotNull
        @Schema(description = "The employee id of the user to be mocked", example = "123456")
        private Integer employeeId;

        @Schema(description = "The duration of the mocking, if this parameter is not provided the default duration is PT12H", example = "PT1H")
        private Duration duration;

        public Duration getDuration() {
            if (duration == null)
                return Duration.ofHours(12);

            return duration;
        }
    }

    private static class ApplicantResponse extends MultipleItemsResponse<ApplicantDto> {
    }

    @RolesAllowed("users_view")
    @GetMapping
    @Operation(summary = "Search users", description = """
            Priority: text, ui-entity, others</BR>
            If text is provided fast search will be performed.</BR>
            If ui-entity is provided a single event will be returned</BR>
            in the other case a complete search will be performed.""")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "Users retrieved successfully",
                    content = @Content(
                            schema = @Schema(
                                    oneOf = CompleteUsersSearchResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<PagedResponse<UserDto>> getUsers(
            @Parameter(description = "Text used to look for entity by full-text search</BR>" +
                                     "the search will be performed on the field fullName, emails and employeeId</BR>" +
                                     "this field has the priority on the others.", example = "mis")
            @RequestParam(required = false) String text,

            @Parameter(description = "Used to get a specific entity", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @RequestParam(name = "ui-user", required = false) UUID uiUser,

            @Parameter(description = "This field restrict the search on the entity that belongs to the provided groups")
            @RequestParam(name = "group", required = false) Set<UUID> groups,

            @Parameter(description = "This field restrict the search on the entity that belongs to the provided divisions")
            @RequestParam(name = "ui-division", required = false) Set<UUID> uiDivisions,

            @Parameter(description = "This field restrict the search on the entity that are of the specified types")
            @RequestParam(name = "user-type", required = false) Set<PrincipalType> userTypes,

            @Parameter(description = "Filter used to look for users by their ship.", example = "7e9d82ca-4c5b-4064-aa94-2c2889c319f6")
            @RequestParam(name = "ship", required = false) Set<UUID> ships,

            @Parameter(description = "The field that should be entity for the sort</BR>" +
                                     "Direction can be specified adding ,{direction}. allowed directions: ASC,DESC", example = "publicationDate,DESC")
            @RequestParam(required = false) List<String> order,

            @Parameter(description = "Restrict the search to user that logged at least once from the provided clients", example = "DASHBOARD")
            @RequestParam(name = "logged-client", required = false) Set<ClientType> clientTypeSet,

            @Parameter(description = "Restrict the search to user that logged at least once from the provided date", example = "2021-01-01T00:00:00Z")
            @RequestParam(name = "logged-from", required = false) Instant loginInstant,

            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        if (uiUser != null)
            return ok(userService.search(uiUser));

        return ok(userService.search(text, groups, userTypes, ships, uiDivisions, PagingUtils.getPageRequest(page, size, order), clientTypeSet, loginInstant));
    }

    @RolesAllowed("users_view")
    @GetMapping("/applicantsFiltered")
    @Operation(summary = "get applicant")
    @ApiResponses(
            value = {@ApiResponse(
                    responseCode = "200",
                    description = "Applicant retrieved successfully",
                    content = @Content(
                            schema = @Schema(implementation = ApplicantResponse.class))),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Bad request",
                            content = {@Content(
                                    schema = @Schema(implementation = ErrorResponse.class))})})
    public ResponseEntity<MultipleItemsResponse<ApplicantDto>> getApplicantsFiltered(
            @RequestParam UUID uiShip,
            @RequestParam UUID uiBusinessUnit,
            @RequestParam EngagementStatus engagementStatus,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {

        return ok(userService.getAllApplicantByShipAndBuAndStatus(uiShip, uiBusinessUnit, engagementStatus, start, end));
   }

    private static class UserTypeResponse extends MultipleItemsResponse<PrincipalType> {
    }

    private static class CompleteUsersSearchResponse extends PagedResponse<UserDto> {
    }
}
