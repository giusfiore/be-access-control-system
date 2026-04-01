package com.msccruises.host.app.acs.services.sync.organization.repositories.entities;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class ManagerMapping {
    private UUID uiJob;
    private UUID uiManager;
    private String managerName;
    private String topic;
}
