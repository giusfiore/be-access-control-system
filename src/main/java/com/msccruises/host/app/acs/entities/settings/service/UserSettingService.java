package com.msccruises.host.app.acs.entities.settings.service;

import com.msccruises.host.app.acs.entities.settings.dto.UserSettingDto;
import com.msccruises.host.app.acs.entities.settings.dto.UserSettingRto;
import com.msccruises.host.app.acs.entities.settings.entity.Setting;
import com.msccruises.host.app.acs.entities.settings.entity.UserSetting;
import com.msccruises.host.app.acs.entities.settings.mapper.UserSettingMapper;
import com.msccruises.host.app.acs.entities.settings.repository.SettingRepository;
import com.msccruises.host.app.acs.entities.settings.repository.UserSettingRepository;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.commons.error.ElementNotFoundException;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.lang.Nullable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@AllArgsConstructor
public class UserSettingService {
    private final UserRepository userRepository;
    private final SettingRepository settingRepository;
    private final UserSettingRepository userSettingRepository;
    private final UserSettingMapper userSettingMapper;
    private final MongoTemplate mongoTemplate;

    private static boolean changeIsDoneByCurrentUser(UUID userId) {
        UUID currentUser;

        try {
            currentUser = AuthenticatedUserInfo.getUiUser();
        } catch (Exception e) {
            return false;
        }

        return Objects.equals(currentUser, userId);
    }

    public List<UserSettingDto> getAllUserSettingsForUserId(UUID userId) {
        return mapToResponse(
                userSettingRepository
                        .findSettingForUser(userId));
    }

    public List<UserSettingDto> patchUserSetting(UUID userId, @Nullable Integer employeeId, Set<UserSettingRto> userSettings) {
        final var modifiedSettings = userSettings
                .stream()
                .map(userSettingRto -> patchUserSetting(userId, employeeId, userSettingRto))
                .collect(Collectors.toList());

        userSettingRepository.saveAll(modifiedSettings);

        return mapToResponse(modifiedSettings);
    }

    private UserSetting patchUserSetting(UUID userId, Integer employeeId, UserSettingRto userSettingRto) {
        final var targetSetting = settingRepository
                .findByKey(userSettingRto.getKey())
                .orElseThrow(() -> new ElementNotFoundException("Setting not found with key: " + userSettingRto.getKey()));

        final var userSetting = userSettingRepository
                .findByUserAndSettingKey(userId, targetSetting.getKey())
                .orElseGet(() -> getNewUserSetting(userId, employeeId, targetSetting));

        final var validationRegex = targetSetting.getValidationRegex();
        final var value = userSettingRto.getValue();
        if (validationRegex != null && !value.matches(validationRegex))
            throw new IllegalArgumentException("Value does not match validation regex");

        userSetting.setValue(value);
        userSetting.setSetByUser(changeIsDoneByCurrentUser(userId));

        return userSetting;
    }

    public void patchExistingUserSetting(String key, Setting savedSetting) {
        userSettingRepository.patchAllUserSetting(
                key,
                savedSetting.getLabel(),
                savedSetting.getValidationRegex(),
                savedSetting.getGroup(),
                savedSetting.getGroupOrder());
    }

    public void initializeSetting(UUID uiUser, Integer employeeId, Setting setting) {
        final var userSetting = getNewUserSetting(uiUser, employeeId, setting);
        userSettingRepository.save(userSetting);
    }

    @Async
    public void initializeSettingForAllUser(String key, Setting savedSetting) {
        userRepository.findAllIds()
                .stream()
                .map(IdDto::new)
                .filter(id -> !userSettingRepository.existsByKeyAndUiUser(key, id.getUserId()))
                .map(idDto -> getNewUserSetting(idDto.getUserId(), idDto.getEmployeeId(), savedSetting))
                .forEach(userSettingRepository::save);
    }

    private UserSetting getNewUserSetting(UUID userId, Integer employeeId, Setting targetSetting) {
        return new UserSetting(
                userId,
                employeeId,
                targetSetting.getKey(),
                targetSetting.getLabel(),
                targetSetting.getDefaultValue(),
                targetSetting.getValidationRegex(),
                changeIsDoneByCurrentUser(userId),
                targetSetting.getGroup(),
                targetSetting.getGroupOrder());
    }

    @Getter
    public static class IdDto {
        private final UUID userId;
        private final Integer employeeId;

        public IdDto(User u) {
            this.userId = u.getId();
            this.employeeId = u.getHostUserInfo() == null ? null : u.getHostUserInfo().getEmployeeId();
        }
    }

    private List<UserSettingDto> mapToResponse(List<UserSetting> modifiedSettings) {
        return modifiedSettings
                .stream()
                .map(userSettingMapper::toDto)
                .filter(Objects::nonNull)
                .sorted(this::comparator)
                .collect(Collectors.toList());
    }

    private int comparator(UserSettingDto one, UserSettingDto other) {
        final var oneGroup = one.getGroup();
        final var oneGroupOrder = one.getGroupOrder();

        final var otherGroup = other.getGroup();
        final var otherGroupOrder = other.getGroupOrder();

        int groupComparison = StringUtils.compare(oneGroup, otherGroup);
        return groupComparison != 0
                ? groupComparison
                : Integer.compare(oneGroupOrder, otherGroupOrder);
    }
}
