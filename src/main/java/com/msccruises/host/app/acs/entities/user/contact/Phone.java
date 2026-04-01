package com.msccruises.host.app.acs.entities.user.contact;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Phone {
    private UUID pelagoKey;
    private PhoneType type;
    private String internationalPrefix;
    private String areaCode;
    private String number;

    public String getFullNumber() {
        final var phoneNumberBuilder = new StringBuilder();

        if (internationalPrefix != null)
            phoneNumberBuilder.append(internationalPrefix);

        if (areaCode != null)
            phoneNumberBuilder.append(areaCode);

        if (number != null)
            phoneNumberBuilder.append(number);

        return phoneNumberBuilder.toString();
    }

    public Phone(UUID pelagoKey) {
        this.pelagoKey = pelagoKey;
    }
}
