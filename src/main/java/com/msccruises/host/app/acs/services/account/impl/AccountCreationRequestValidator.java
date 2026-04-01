package com.msccruises.host.app.acs.services.account.impl;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.services.account.AccountCreationRequest;

public interface AccountCreationRequestValidator extends Comparable<AccountCreationRequestValidator> {

    int sortingOrder();

    void validate(AccountCreationRequest request, User user);


    @Override
    default int compareTo(AccountCreationRequestValidator o) {
        if(this.sortingOrder() < o.sortingOrder()) {
            return -1;
        } else if(this.sortingOrder() > o.sortingOrder()) {
            return 1;
        } else {
            return 0;
        }
    }
}
