package com.msccruises.host.app.acs.services.sync.organization.repositories.entities;

import com.msccruises.host.app.acs.entities.org.ManagerTopic;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collection;
import java.util.UUID;

import static com.msccruises.host.app.acs.Constant.EXPLORA_UI;

@Getter
@AllArgsConstructor
public enum ManagerMappingInfo {
    EXPLORA_LMS("Explora LMS", ManagerTopic.LSM, EXPLORA_UI);

    private final String topic;
    private final ManagerTopic managerTopic;
    private final UUID uiBusinessUnit;

    public static Collection<ManagerMappingInfo> fromBusinessUnit(UUID uiBusinessUnit) {
        return Arrays.stream(ManagerMappingInfo.values())
                .filter(topic -> topic.getUiBusinessUnit().equals(uiBusinessUnit))
                .toList();
    }

    public static ManagerMappingInfo fromTopic(String topic) {
        return Arrays.stream(ManagerMappingInfo.values())
                .filter(managerMapping -> managerMapping.getTopic().equals(topic))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No such topic: " + topic));
    }
}
