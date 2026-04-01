package com.msccruises.host.app.acs.services.users.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MockDto {
    private Boolean success;

    private String message;

    private UUID uiMockedUser;
}
