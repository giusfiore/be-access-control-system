package com.msccruises.host.app.acs.services.account.impl;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.services.account.AccountActionResponse;

import java.util.UUID;

public interface DelegatedAccountService {
    AccountActionResponse create(User user);

    AccountActionResponse delete(User user);

    boolean supports(UUID uiBusinessUnit);
}
