package com.msccruises.host.app.acs.entities.settings.mapper;

import com.msccruises.host.app.acs.entities.settings.dto.SettingDto;
import com.msccruises.host.app.acs.entities.settings.dto.SettingRto;
import com.msccruises.host.app.acs.entities.settings.entity.Setting;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SettingMapper {
    @Mapping(target = "key", source = "setting.key")
    @Mapping(target = "label", source = "setting.label")
    @Mapping(target = "defaultValue", source = "setting.defaultValue")
    @Mapping(target = "validationRegex", source = "setting.validationRegex")
    @Mapping(target = "required", source = "setting.required")
    @Mapping(target = "group", source = "setting.group")
    @Mapping(target = "groupOrder", source = "setting.groupOrder")
    SettingDto toDto(Setting setting);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "label", source = "settingRto.label")
    @Mapping(target = "key", ignore = true)
    @Mapping(target = "defaultValue", source = "settingRto.defaultValue")
    @Mapping(target = "validationRegex", source = "settingRto.validationRegex")
    @Mapping(target = "required", source = "settingRto.required")
    @Mapping(target = "group", source = "settingRto.group")
    @Mapping(target = "groupOrder", source = "settingRto.groupOrder")
    Setting patchSetting(@MappingTarget Setting targetSetting, SettingRto settingRto);
}
