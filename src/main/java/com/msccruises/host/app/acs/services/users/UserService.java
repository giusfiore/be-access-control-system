package com.msccruises.host.app.acs.services.users;

import com.msccruises.host.app.acs.entities.member.Member;
import com.msccruises.host.app.acs.entities.user.host.engagement.EngagementStatus;
import com.msccruises.host.app.acs.services.users.dto.MockDto;
import com.msccruises.host.app.acs.services.users.dto.user.ApplicantDto;
import com.msccruises.host.app.acs.services.users.dto.user.UserDto;
import com.msccruises.host.app.acs.services.users.dto.user.UserIdType;
import com.msccruises.host.app.resource.server.authentication.ClientType;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface UserService {
    Page<UserDto> search(@Nullable String text,
                         @Nullable Set<UUID> groups,
                         @Nullable Set<PrincipalType> userTypes,
                         @Nullable Set<UUID> ships,
                         @Nullable Set<UUID> uiDivisions,
                         @NonNull PageRequest pageRequest,
                         @NonNull Set<ClientType> clientTypeSet,
                         @NonNull Instant loginInstant);

    Page<UserDto> search(@NonNull UUID uiUser);

    Set<UUID> getValidUserIds(@NonNull Set<UUID> uiUsers);

    List<ApplicantDto> getApplicant(@NonNull UserIdType from, @NonNull Set<UUID> ids);

    List<ApplicantDto> getAllApplicant();

    void activate(UUID uiUser);

    void deactivate(UUID uiUser);

    MockDto mock(UUID uiUser, Integer employeeId, Duration duration);

    void unmock(UUID uiUser);

    void addUserToOktaDashboardGroup(Set<Member> member);

    void sync(UUID uiUser);

    List<ApplicantDto> getAllApplicantByShipAndBuAndStatus(UUID uiShip, UUID uiBusinessUnit, EngagementStatus engagementStatus, LocalDate start, LocalDate end);
}
