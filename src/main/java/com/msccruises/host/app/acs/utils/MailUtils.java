package com.msccruises.host.app.acs.utils;


import lombok.experimental.UtilityClass;

@UtilityClass
public class MailUtils {

    public String obfuscateEmail(String mail) {

        final var atIndex = mail.indexOf('@');

        final var username = mail.substring(0, atIndex);
        final var domain = mail.substring(atIndex);

        if (username.length() > 2) {
            final var stars = "*".repeat(username.length() - 2);
            final var anonymizedUsername = String.format("%s%s%s",
                    username.charAt(0),
                    stars,
                    username.charAt(username.length() - 1));
            return anonymizedUsername + domain;
        } else {
            return mail;
        }
    }
}
