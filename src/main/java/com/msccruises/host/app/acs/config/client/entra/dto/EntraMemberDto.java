package com.msccruises.host.app.acs.config.client.entra.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.msccruises.host.app.acs.Constant;
import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import com.msccruises.host.app.acs.job.adapter.Member;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EntraMemberDto implements Member {

    private String id;
    private String givenName;
    private String surname;
    private String userPrincipalName;
    private String officeLocation;
    private String jobTitle;
    private Integer employeeId;
    private Boolean accountEnabled;
    private Instant lastPasswordChangeDateTime;
    private Instant createdDateTime;


    @JsonSetter("employeeId")
    public void setEmployeeId(String employeeId) {

        if(employeeId == null)
            return;

        final var cleaned = employeeId.chars()
                .filter(Character::isDigit)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();

        this.employeeId = cleaned.isEmpty()
                ? null
                : Integer.parseInt(cleaned);
    }

    @Override
    public UUID getBusinessUnitUUID() {
        return Constant.CONTEMPORARY_UI;
    }

    @Override
    public ProvidersKey getProvidersKey() {
        return ProvidersKey.CONTEMPORARY_ENTRA;
    }
}
