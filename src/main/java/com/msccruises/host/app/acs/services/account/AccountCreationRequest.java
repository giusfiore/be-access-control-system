package com.msccruises.host.app.acs.services.account;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountCreationRequest {
    @NotNull
    @Min(1)
    @Schema(description = "The street of the address",
            example = "158796")
    private Integer employeeId;

    @NotNull
    @Schema(description = "the date of birth in ISO8601 format",
            example = "2024-03-22")
    private LocalDate dateOfBirth;

    @Min(10000)
    @Min(99999)
    @Schema(description = "The verification code received in the email",
            example = "28563")
    private Integer verificationCode;

    @Override
    public String toString() {
        return "AccountCreationRequest{" +
                "employeeId=" + employeeId +
                ", dateOfBirth=" + dateOfBirth +
                ", verificationCode=" + verificationCode +
                '}';
    }
}
