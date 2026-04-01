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
public class VerificationCodeNotification implements Notification {
    private final UUID uiBusinessUnit;
    private final String fullName;
    private final String expireIn;
    private final String personalEmail;
    private final String verificationCode;


    @Override
    public Collection<String> getRecipient() {
        return List.of(personalEmail);
    }

    @Override
    public NotificationType getType() {
        return NotificationType.MAIL;
    }

    @Override
    public String getTemplateName() {
        return "verification-code";
    }

    @Override
    public Collection<String> getAttachmentIds() {
        return List.of("msc-logo");
    }

    @Override
    public Map<String, Object> getTemplateVariables() {
        return Map.of(
                "fullName", fullName,
                "verificationCode", verificationCode,
                "expireIn", expireIn);
    }
}
