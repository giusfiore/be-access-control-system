package com.msccruises.host.app.acs.services.users.impl;

import com.msccruises.host.app.acs.config.client.host.AssetCluster;
import com.msccruises.host.app.acs.config.client.host.CoreProxy;
import com.msccruises.host.app.acs.config.client.pelago.crew.CrewProxy;
import com.msccruises.host.app.acs.config.client.pelago.skill.SkillProxy;
import com.msccruises.host.app.acs.config.client.pelago.skill.dto.KnowLanguageDto;
import com.msccruises.host.app.acs.config.client.pelago.staging.StagingAreaProxy;
import com.msccruises.host.app.acs.config.client.pelago.staging.rto.PersonalInfoUpdateRto;
import com.msccruises.host.app.acs.entities.policy.KnownPolicy;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.entities.user.host.engagement.EngagementStatus;
import com.msccruises.host.app.acs.entities.userUpdate.UserUpdateRepository;
import com.msccruises.host.app.acs.services.engagement.dto.PersonalInfoUpdateDto;
import com.msccruises.host.app.acs.services.engagement.dto.PersonalInfoUpdateResultDto;
import com.msccruises.host.app.acs.services.groups.MemberService;
import com.msccruises.host.app.acs.services.policy.UserPolicyService;
import com.msccruises.host.app.acs.services.users.UserSelfService;
import com.msccruises.host.app.acs.services.users.dto.user.SelfUserDto;
import com.msccruises.host.app.acs.services.users.location.UserLocationService;
import com.msccruises.host.app.acs.services.users.mapper.UserMapper;
import com.msccruises.host.app.commons.error.ElementNotFoundException;
import com.msccruises.host.app.commons.error.ProxyException;
import com.msccruises.host.app.commons.error.ServiceException;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static java.lang.Boolean.TRUE;

@Slf4j
@Component
@AllArgsConstructor
public class DefaultUserSelfService implements UserSelfService {
    private final UserMapper userMapper;
    private final UserPolicyService userPolicyService;

    private final UserRepository userRepository;

    private final UserLocationService userLocationService;
    private final MemberService memberService;

    private final CoreProxy coreProxy;
    private final SkillProxy skillProxy;
    private final StagingAreaProxy stagingAreaProxy;
    private final CrewProxy crewProxy;

    private final UserLoginMonitoringService userLoginMonitoringService;

    private final UserUpdateRepository userUpdateRepository;


    @Override
    public SelfUserDto getUserInfo(Boolean startSession) {
        final var uiUser = AuthenticatedUserInfo.getUiUser();
        final var uiBusinessUnit = AuthenticatedUserInfo.getUiBusinessUnit();

        final var user = userRepository.findById(uiUser)
                .orElseThrow(() -> new ElementNotFoundException("User not found"));

        final var membership = memberService.getMembersGroups(uiUser);

        if (TRUE.equals(startSession))
            userLoginMonitoringService.registerLogin(user);

        int newEngagementCounter = countProposalEngagements(user);

        return userMapper.toSelfUserDto(
                user,
                getLanguages(user),
                userLocationService.getUserLocation(uiBusinessUnit, user),
                membership,
                userPolicyService.isPolicyEnabled(user, KnownPolicy.LMS),
                userPolicyService.isNewPolicyEnabled(user, KnownPolicy.DOC_MGMT),
                userPolicyService.isNewPolicyEnabled(user, KnownPolicy.SELF_ENGAGEMENT),
                userPolicyService.isPolicyEnabled(user, KnownPolicy.TRAVEL),
                userPolicyService.isNewPolicyEnabled(user, KnownPolicy.PERSONAL_DATA),
                newEngagementCounter,
                returnTypeCrewSeniority(user.getHostUserInfo() != null ? user.getHostUserInfo().getUiEmployee() : null));
    }

    private String returnTypeCrewSeniority(UUID uiEmployee) {
        if (uiEmployee == null) {
            return null;
        }
        try {
            ResponseEntity<String> responseEntity = crewProxy.typeCrewSeniority(uiEmployee);
            var type = responseEntity.getBody();
            return switch (Objects.requireNonNull(type)) {
                case "applicant" -> "applicant";
                case "newHire" -> "newHire";
                case "returning" -> "returning";
                default -> null;
            };
        } catch (Exception e) {
            log.error("Error retrieving crew seniority for uiEmployee: {}", uiEmployee, e);
            return null;
        }
    }

    private int countProposalEngagements(User user) {
        if (user.getHostUserInfo() == null) {
            log.debug("User {} has no host user info", user.getId());
            return 0;
        }

        if (user.getHostUserInfo().getEngagements().isEmpty()) {
            log.debug("User {} has no engagements", user.getId());
            return 0;
        }

        final var engagements = user.getHostUserInfo().getEngagements();

        long proposalCount = engagements.stream()
                .filter(Objects::nonNull)
                .filter(engagement -> engagement.getStatus() == EngagementStatus.PROPOSAL)
                .count();

        log.debug("User {} has {} engagement proposals", user.getId(), proposalCount);

        return Math.toIntExact(proposalCount);
    }

    private List<KnowLanguageDto> getLanguages(User user) {
        if (user.getHostUserInfo() == null)
            return List.of();

        final var uiEmployee = user.getHostUserInfo().getUiEmployee();
        if (uiEmployee == null)
            return List.of();

        try {
            final var response = skillProxy.getKnowLanguages(uiEmployee);
            if (response == null)
                throw new ElementNotFoundException("Languages not found");

            return response.getResult();
        } catch (Exception e) {
            final var errorMessage = "Cannot retrieve languages for user with uiEmployee: " + uiEmployee + "... returning no info";
            log.error(errorMessage);
            return List.of();
        }
    }

    @Override
    public UUID uploadUserPhoto(MultipartFile file) {
        final var uiUser = AuthenticatedUserInfo.getUiUser();

        try {
            coreProxy.updateAsset(uiUser, file, AssetCluster.USER);
            return uiUser;
        } catch (ProxyException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceException("Unexpected error during photo upload", HttpStatus.INTERNAL_SERVER_ERROR, e, "Cannot upload user photo");
        }
    }

    @Override
    public void handleDeleteRequest() {
        final var uiUser = AuthenticatedUserInfo.getUiUser();

        final var user = userRepository
                .findById(uiUser)
                .orElseThrow(() -> new ElementNotFoundException("User not found"));

        log.info("Deleting identity with uiEmployee: {}", uiUser);
        try {
            final var now = Instant.now();

            if (user.getDeletionsRequest() == null)
                user.setDeletionsRequest(new ArrayList<>(1));

            user.getDeletionsRequest().add(now);

            userRepository.save(user);
        } catch (Exception e) {
            final var errorMessage = "Cannot register account deletion request on core for uiEmployee: " + uiUser;
            log.error(errorMessage, e);
        }
    }

    @Override
    public boolean alreadySeen(UUID uiUser, LocalDate pelagoActual, LocalDate pelagoLowerBound) {
        final var user = userRepository
                .findById(uiUser)
                .orElseThrow(() -> new ElementNotFoundException("User not found"));

        final var hostUserInfo = user.getHostUserInfo();
        final var availabilityViewInfo = hostUserInfo.getAvailabilityViewInfo();

        if (Objects.equals(availabilityViewInfo.getActual(), pelagoActual)
                && Objects.equals(availabilityViewInfo.getLowerBound(), pelagoLowerBound))
            return true;

        availabilityViewInfo.setActual(pelagoActual);
        availabilityViewInfo.setLowerBound(pelagoLowerBound);

        userRepository.save(user);

        return false;
    }

    @Override
    public PersonalInfoUpdateResultDto updatePersonalInfo(PersonalInfoUpdateDto request) {
        final var uiUser = AuthenticatedUserInfo.getUiUser();

        log.info("Updating personal info for user: {}", uiUser);

        final var user = userRepository.findById(uiUser)
                .orElseThrow(() -> new ElementNotFoundException("User not found: " + uiUser));


        if(!userPolicyService.isPolicyEnabled(user, KnownPolicy.PERSONAL_DATA)){
            throw new ServiceException("Personal data update is not allowed for this user", HttpStatus.FORBIDDEN, "User is not authorized to update personal data");
        }

        final var hostUserInfo = user.getHostUserInfo();
        if (hostUserInfo == null) {
            throw new ServiceException("Host user info not found", HttpStatus.BAD_REQUEST, "User is not a host user");
        }

        final var uiEmployee = hostUserInfo.getUiEmployee();
        if (uiEmployee == null) {
            throw new ServiceException("Employee info not found", HttpStatus.BAD_REQUEST, "Employee information is missing");
        }

        // todo se avanza tempo aggiungere step di validazione BE sui campi modificati usando regex presi da staging area

        try {
            PersonalInfoUpdateRto stagingRequest = userMapper.toPersonalInfoUpdateRto(request, user);
            final var response = stagingAreaProxy.stagePersonalInfoUpdate(stagingRequest);

            final var resultDto = userMapper.toResultDto(response);

            log.info("Personal info update submitted successfully for user: {} with staging ID: {}",
                    uiUser, response.getStagingId());

            return resultDto;

        } catch (ProxyException e) {
            log.error("Proxy error while updating personal info for user: {}", uiUser, e);
            throw new ServiceException("External service error", HttpStatus.BAD_GATEWAY, e, "Unable to process personal info update");
        } catch (Exception e) {
            log.error("Unexpected error while updating personal info for user: {}", uiUser, e);
            throw new ServiceException("Unexpected error during personal info update", HttpStatus.INTERNAL_SERVER_ERROR, e, "Failed to update personal information");
        }
    }
}