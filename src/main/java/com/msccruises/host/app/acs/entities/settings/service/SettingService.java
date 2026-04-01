package com.msccruises.host.app.acs.entities.settings.service;

import com.msccruises.host.app.acs.entities.settings.dto.SettingDto;
import com.msccruises.host.app.acs.entities.settings.dto.SettingRto;
import com.msccruises.host.app.acs.entities.settings.entity.Setting;
import com.msccruises.host.app.acs.entities.settings.mapper.SettingMapper;
import com.msccruises.host.app.acs.entities.settings.repository.SettingRepository;
import com.msccruises.host.app.commons.error.ServiceException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@AllArgsConstructor
public class SettingService {
    private final SettingRepository settingRepository;
    private final UserSettingService userSettingService;
    private final SettingMapper settingMapper;

    public List<SettingDto> getAllSettings() {
        return settingRepository
                .findAll()
                .stream()
                .map(settingMapper::toDto)
                .toList();
    }

    private static Setting initSetting(String key, SettingRto settingRto) {
        return new Setting(key,
                settingRto.getLabel(),
                settingRto.getDefaultValue(),
                settingRto.getValidationRegex(),
                settingRto.getRequired(),
                settingRto.getGroup(),
                settingRto.getGroupOrder());
    }

    public SettingDto patchSetting(@NonNull String key, SettingRto settingRto) {
        final var targetSetting = settingRepository
                .findByKey(key)
                .orElse(initSetting(key, settingRto));

        final var patchedSetting = settingMapper.patchSetting(targetSetting, settingRto);
        final var collisionCount = settingRepository.existsGroupDuplication(key, settingRto.getGroup(), settingRto.getGroupOrder());
        if (collisionCount > 0)
            throw new ServiceException("Exist other key with same group and groupOrder", HttpStatus.BAD_REQUEST, "Exist other key with same group and groupOrder");
        final var savedSetting = settingRepository.save(patchedSetting);

        userSettingService.patchExistingUserSetting(key, savedSetting);

        if (savedSetting.isRequired())
            userSettingService.initializeSettingForAllUser(key, savedSetting);

        return settingMapper.toDto(savedSetting);
    }

    public void initializeSettings(UUID uiUser, Integer employeeId) {
        settingRepository
                .findAll()
                .stream()
                .filter(Setting::isRequired)
                .forEach(setting -> userSettingService.initializeSetting(uiUser, employeeId, setting));
    }
}
