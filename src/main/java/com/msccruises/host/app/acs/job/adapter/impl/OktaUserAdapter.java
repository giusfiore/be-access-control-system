package com.msccruises.host.app.acs.job.adapter.impl;

import com.msccruises.host.app.acs.Constant;
import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import com.msccruises.host.app.acs.job.adapter.Member;
import com.msccruises.host.app.okta.client.proxy.okta.OktaUserResponseDto;
import lombok.AllArgsConstructor;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;

@AllArgsConstructor
public class OktaUserAdapter implements Member {
    private final OktaUserResponseDto oktaUser;

    @Override
    public String getId() {
        return oktaUser.getId();
    }

    @Override
    public String getUserPrincipalName() {
        return oktaUser.getProfile().getLogin();
    }

    @Override
    public Integer getEmployeeId() {
        if (oktaUser == null)
            return null;

        if (oktaUser.getProfile() == null)
            return null;

        final var employeeId = oktaUser.getProfile().getEmployeeId();
        if (employeeId == null)
            return null;
        try {
            return Integer.parseInt(employeeId);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public Boolean getAccountEnabled() {
        return oktaUser.isActive();
    }

    @Override
    public Instant getLastPasswordChangeDateTime() {
        return oktaUser.getPasswordChanged() == null
                ? null
                : oktaUser.getPasswordChanged().toInstant(ZoneOffset.UTC);
    }

    @Override
    public UUID getBusinessUnitUUID() {
        return Constant.EXPLORA_UI;
    }

    @Override
    public ProvidersKey getProvidersKey() {
        return ProvidersKey.EXPLORA_OKTA;
    }
}
