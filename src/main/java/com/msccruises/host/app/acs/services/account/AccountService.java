package com.msccruises.host.app.acs.services.account;

import com.msccruises.host.app.acs.config.client.pelago.processor.dto.OktaAccountInfoRto;

public interface AccountService {
    AccountActionResponse createFromUnauthenticatedUser(AccountCreationRequest request);

    AccountActionResponse create(AccountActionRequest request);

    AccountActionResponse delete(AccountActionRequest request);

    void update(OktaAccountInfoRto request);
}
