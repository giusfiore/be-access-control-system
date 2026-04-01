package com.msccruises.host.app.acs.entities.settings.mapper;

import com.msccruises.host.app.acs.entities.settings.dto.UserSettingDto;
import com.msccruises.host.app.acs.entities.settings.entity.UserSetting;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserSettingMapper {
    @Mapping(target = "key", source = "userSetting.key")
    @Mapping(target = "label", source = "userSetting.label")
    @Mapping(target = "value", source = "userSetting.value")
    @Mapping(target = "validationRegex", source = "userSetting.validationRegex")
    @Mapping(target = "group", source = "userSetting.group")
    @Mapping(target = "groupOrder", source = "userSetting.groupOrder")
    @Mapping(target = "setByUser", source = "userSetting.setByUser")
    UserSettingDto toDto(UserSetting userSetting);
}
