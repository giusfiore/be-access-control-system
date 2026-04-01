package com.msccruises.host.app.acs.entities.user.contact;

import jakarta.validation.constraints.Email;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static com.msccruises.host.app.acs.entities.user.contact.ContactSource.PELAGO;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Mail {
    @Email
    private String email;

    private Instant validationDate;

    private ContactType contactType;

    private ContactSource source;

    public Mail(ContactType contactType, ContactSource contactSource) {
        this.contactType = contactType;
        this.source = contactSource;
    }

    public boolean isPrimary() {
        return PELAGO.equals(source);
    }

    public boolean isValidated() {
        if(validationDate == null)
            return false;

        final var truncatedValidationDate = validationDate.truncatedTo(ChronoUnit.DAYS);
        final var now = Instant.now().truncatedTo(ChronoUnit.DAYS);

        return !now.isBefore(truncatedValidationDate);
    }
}
