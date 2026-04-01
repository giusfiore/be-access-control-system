package com.msccruises.host.app.acs.services.sync.token.in;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserDeviceToken {
    private String deviceId;
    private String deviceName;
    private String deviceToken;
    private String platform;
    private String platformVersion;
    private String manufacturer;
    private String hardware;
    private LocalDateTime registeredAt;
    private Boolean isActive;
    private Boolean isPhysicalDevice;
    private String androidChannelId;
    private String androidPriority;
    private String iosCategory;
    private String iosSound;
    private String huaweiIcon;
    private String huaweiColor;
}
