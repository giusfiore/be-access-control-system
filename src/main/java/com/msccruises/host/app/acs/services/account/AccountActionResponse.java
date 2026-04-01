package com.msccruises.host.app.acs.services.account;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountActionResponse {
    private String message;

    @Override
    public String toString() {
        return "AccountActionResponse{" +
                "message='" + message + '\'' +
                '}';
    }
}
