package com.msccruises.host.app.acs.services.sync.token.out;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Document
@NoArgsConstructor
@AllArgsConstructor
public class Device {
    @Id
    private String id;
    private String deviceId;
    private UUID uiUser;
    private UUID uiEmployee;
    private Integer employeeId;
    private String deviceName;
    private String deviceToken;
    private Platform platform;
    private String platformVersion;
    private String manufacturer;
    private String hardware;
    private Instant registeredAt;
    private Boolean isActive;
}
