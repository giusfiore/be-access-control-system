package com.msccruises.host.app.acs.services.users.impl;

import com.msccruises.host.app.acs.config.client.pelago.crew.CrewProxy;
import com.msccruises.host.app.acs.entities.member.Member;
import com.msccruises.host.app.acs.entities.policy.KnownPolicy;
import com.msccruises.host.app.acs.entities.user.*;
import com.msccruises.host.app.acs.entities.user.host.engagement.EngagementStatus;
import com.msccruises.host.app.acs.services.groups.MemberService;
import com.msccruises.host.app.acs.services.ipd.IdpGroupType;
import com.msccruises.host.app.acs.services.ipd.impl.OktaIdpService;
import com.msccruises.host.app.acs.services.policy.UserPolicyService;
import com.msccruises.host.app.acs.services.sync.engagement.EngagementSyncService;
import com.msccruises.host.app.acs.services.users.UserService;
import com.msccruises.host.app.acs.services.users.dto.MockDto;
import com.msccruises.host.app.acs.services.users.dto.user.ApplicantDto;
import com.msccruises.host.app.acs.services.users.dto.user.UserDto;
import com.msccruises.host.app.acs.services.users.dto.user.UserIdType;
import com.msccruises.host.app.acs.services.users.mapper.UserMapper;
import com.msccruises.host.app.commons.error.ElementNotFoundException;
import com.msccruises.host.app.commons.error.ServiceException;
import com.msccruises.host.app.resource.server.authentication.ClientType;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

@Slf4j
@Component
@AllArgsConstructor
public class DefaultUserService implements UserService {
    private final UserRepository userRepository;
    private final MemberService memberService;
    private final UserPolicyService userPolicyService;
    private final UserCustomRepository userCustomRepository;
    private final OktaIdpService oktaIdpService;

    private final UserMapper userMapper;
    private final CrewProxy crewProxy;
    private final EngagementSyncService engagementSyncService;

    @Override
    public Page<UserDto> search(@NonNull UUID uiUser) {
        final var users = userRepository
                .findById(uiUser)
                .map(List::of)
                .map(PageImpl::new)
                .orElseThrow(() -> {
                    var message = String.format("User not found: %s", uiUser);
                    return new ElementNotFoundException(message);
                });

        return getUserDtos(users);
    }

    @Override
    public Page<UserDto> search(@Nullable String text,
                                @Nullable Set<UUID> groups,
                                @Nullable Set<PrincipalType> userTypes,
                                @Nullable Set<UUID> ships,
                                @Nullable Set<UUID> uiDivisions,
                                @NonNull PageRequest pageRequest,
                                @NonNull Set<ClientType> clientTypeSet,
                                @NonNull Instant loginInstant) {
        final var users = userCustomRepository.search(
                text,
                groups,
                userTypes,
                ships,
                uiDivisions,
                LocalDate.now(),
                pageRequest,
                clientTypeSet,
                loginInstant);

        return getUserDtos(users);
    }

    private Page<UserDto> getUserDtos(Page<User> users) {
        final var userIds = users
                .map(User::getId)
                .toSet();

        final var memberGroups = memberService.getMembersGroups(userIds);

        return users
                .map(user -> userMapper.toUserDto(
                        user,
                        memberGroups.getOrDefault(user.getId(), List.of()),
                        userPolicyService.isPolicyEnabled(user, KnownPolicy.LMS)));
    }

    private static void throwElementNotFound(String message) {
        throw new ElementNotFoundException(message);
    }

    @Override
    public Set<UUID> getValidUserIds(@NonNull Set<UUID> uiUsers) {
        return userRepository
                .findAllIdById(uiUsers)
                .stream()
                .map(User::getId)
                .collect(Collectors.toSet());
    }

    @Override
    public List<ApplicantDto> getApplicant(@NonNull UserIdType from, @NonNull Set<UUID> ids) {
        final var applicant = switch (from) {
            case USER_ID -> userRepository.findApplicantByUserId(ids);
            case UI_EMPLOYEE -> userRepository.findApplicantByUiEmployee(ids);
        };

        return applicant
                .stream()
                .map(userMapper::toApplicantDto)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public List<ApplicantDto> getAllApplicant() {
        return userRepository
                .findAllApplicant()
                .stream()
                .map(userMapper::toApplicantDto)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public void deactivate(UUID uiUser) {
        userRepository.findById(uiUser)
                .ifPresentOrElse(
                        user -> setActivation(user, false),
                        () -> throwElementNotFound("User with id: " + uiUser + " not found: "));
    }

    @Override
    public MockDto mock(@NonNull UUID uiUser, @NonNull Integer employeeId, @NonNull Duration duration) {
        final var user = userRepository
                .findById(uiUser)
                .orElseThrow(() -> new ElementNotFoundException("User with id: " + uiUser + " not found: "));

        final var target = userRepository
                .findByEmployeeId(employeeId);
        if (target.isEmpty()) {
            crewProxy.requestUserPropagation(employeeId);
            return new MockDto(false, "User with employee id: " + employeeId + " not found, the system will try to self heal.", null);
        }

        final var mockedId = target.get().getId();
        final var until = Instant.now().plusSeconds(duration.getSeconds());

        user.setMockingInfo(new MockingInfo(mockedId, until));

        userRepository.save(user);

        return new MockDto(true, "User with employee id: " + employeeId + " mocked successfully.", mockedId);
    }

    @Override
    public void unmock(@NonNull UUID uiUser) {
        final var user = userRepository
                .findById(uiUser)
                .orElseThrow(() -> new ElementNotFoundException("User with id: " + uiUser + " not found: "));

        user.setMockingInfo(null);

        userRepository.save(user);
    }

    @Override
    public void sync(UUID uiUser) {
        userRepository
                .findById(uiUser)
                .ifPresentOrElse(
                        this::sync,
                        () -> throwElementNotFound("User with id: " + uiUser + " not found: "));
    }

    private void sync(@NonNull User user) {
        final var hostUserInfo = user.getHostUserInfo();
        if (hostUserInfo == null)
            throw new ServiceException("User has no host info", INTERNAL_SERVER_ERROR);

        final var employeeId = hostUserInfo.getEmployeeId();
        if (employeeId == null)
            throw new ServiceException("User has no employeeId", INTERNAL_SERVER_ERROR);

        engagementSyncService.syncEngagement(user);
        crewProxy.requestUserPropagation(employeeId);
    }

    @Async
    @Override
    public void addUserToOktaDashboardGroup(Set<Member> member) {
        member.stream()
                .map(Member::getUserId)
                .map(userRepository::findById)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .flatMap(user -> user.getProviderMapping().stream())
                .filter(providerMapping -> ProvidersKey.EXPLORA_OKTA.equals(providerMapping.getProviderKey()))
                .forEach(externalId -> {
                    try {
                        oktaIdpService.addUserToGroup(IdpGroupType.DASHBOARD, externalId);
                    } catch (Exception e) {
                        log.error("Error adding user to Okta group", e);
                    }
                });
    }

    @Override
    public void activate(UUID uiUser) {
        userRepository.findById(uiUser)
                .ifPresentOrElse(
                        user -> setActivation(user, true),
                        () -> throwElementNotFound("User with id: " + uiUser + " not found: "));
    }

    private void setActivation(User user, boolean status) {
        user.setIsActive(status);
        userRepository.save(user);
    }

    @Override
    public List<ApplicantDto> getAllApplicantByShipAndBuAndStatus(UUID uiShip, UUID uiBusinessUnit, EngagementStatus engagementStatus,
                                                                  LocalDate start, LocalDate end) {
        return userRepository
                .findAllApplicantByUiShipAndEngagementStatus(uiShip, uiBusinessUnit, engagementStatus, start, end)
                .stream()
                .map(userMapper::toApplicantDto)
                .filter(Objects::nonNull)
                .toList();
    }
}
