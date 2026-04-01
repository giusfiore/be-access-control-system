package com.msccruises.host.app.acs.services.account;

import com.msccruises.host.app.notification.contract.dto.Notification;
import com.msccruises.host.app.notification.contract.dto.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class BirthDateNotification implements Notification {
    private final UUID uiBusinessUnit;
    private final String employeeId;

    @Override
    public UUID getUiBusinessUnit() {
        return uiBusinessUnit;
    }

    @Override
    public Collection<String> getRecipient() {
        return List.of();
    }

    @Override
    public NotificationType getType() {
        return NotificationType.MAIL;
    }

    @Override
    public String getTemplateName() {
        return "wrong-birthdate";
    }

    @Override
    public Collection<String> getAttachmentIds()  {
        return List.of("msc-logo");
    }

    @Override
    public Map<String, Object> getTemplateVariables() {
        return Map.of(
                "employeeId", employeeId
        );
    }
}
