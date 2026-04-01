package com.msccruises.host.app.acs.config.client.pelago.processor.dto;

import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import com.msccruises.host.app.acs.job.adapter.Member;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

import static com.msccruises.host.app.acs.Constant.EXPLORA_UI;
import static com.msccruises.host.app.acs.entities.user.ProvidersKey.EXPLORA_OKTA;

@Getter
@Setter
@NoArgsConstructor
public class OktaAccountInfoRto implements Member {
    private Integer employeeId;
    private UUID uiEmployee;
    private String oktaId;
    private String oktaLogin;
    private Boolean active;
    private Instant lastPasswordChange;

    @Override
    public String getId() {
        return oktaId;
    }

    @Override
    public String getUserPrincipalName() {
        return oktaLogin;
    }

    @Override
    public Boolean getAccountEnabled() {
        return active;
    }

    @Override
    public Instant getLastPasswordChangeDateTime() {
        return lastPasswordChange;
    }

    @Override
    public UUID getBusinessUnitUUID() {
        return EXPLORA_UI;
    }

    @Override
    public ProvidersKey getProvidersKey() {
        return EXPLORA_OKTA;
    }
}
