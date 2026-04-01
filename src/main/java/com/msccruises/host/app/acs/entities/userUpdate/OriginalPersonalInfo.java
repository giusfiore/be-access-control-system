package com.msccruises.host.app.acs.entities.userUpdate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OriginalPersonalInfo {
    private String address;
    private String personalEmail;
    private String emergencyEmail;
    private String emergencyRelationship;
    private String emergencyContactName;
    private String telephoneNumber;
    private String emergencyNumber;
}