package com.msccruises.host.app.acs.entities.user;

import com.msccruises.host.app.acs.config.mongo.UuidIdentifiedEntity;
import com.msccruises.host.app.acs.entities.user.contact.Address;
import com.msccruises.host.app.acs.entities.user.contact.ContactSource;
import com.msccruises.host.app.acs.entities.user.contact.Mail;
import com.msccruises.host.app.acs.entities.user.contact.Phone;
import com.msccruises.host.app.acs.entities.user.host.HostUserInfo;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.lang.NonNull;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

import static com.msccruises.host.app.acs.entities.user.ProvidersKey.CONTEMPORARY_ENTRA;
import static com.msccruises.host.app.acs.entities.user.ProvidersKey.EXPLORA_OKTA;

@Getter
@Setter
@Document
@NoArgsConstructor
public class User extends UuidIdentifiedEntity {
    private PrincipalType userType;

    private MockingInfo mockingInfo;

    private String firstName;

    private String lastName;

    private Boolean isActive;

    private Boolean isDeleted;

    private Instant createdOn;

    private String fullNameSearchable;

    private LocalDate dateOfBirth;

    private String gender;

    private Address address;

    private List<Mail> emails;

    private List<Phone> phoneNumbers;

    private Set<ProviderMapping> providerMapping = new HashSet<>();

    private List<Instant> deletionsRequest;

    private HostUserInfo hostUserInfo;

    private Boolean oktaActivity;

    private Set<UUID> signedUpBusinessUnits;

    private Set<UUID> isMemberOf;

    public static User createHostUser(String firstName,
                                      String lastName,
                                      UUID uiBusinessUnit,
                                      UUID uiEmployee,
                                      Integer employeeId,
                                      LocalDate dob) {
        final var user = new User();

        user.setUserType(PrincipalType.HOST);
        user.setIsActive(true);
        user.setIsDeleted(false);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmails(new ArrayList<>());
        user.setPhoneNumbers(new ArrayList<>());
        user.setDeletionsRequest(new ArrayList<>());
        user.setProviderMapping(new HashSet<>());
        user.setHostUserInfo(new HostUserInfo(uiBusinessUnit, uiEmployee, employeeId));
        user.setCreatedOn(Instant.now());
        user.setIsMemberOf(new HashSet<>());
        user.setDateOfBirth(dob);

        return user;
    }

    @NonNull
    public String getFullName() {
        final var hasFirst = StringUtils.hasText(firstName);
        final var hasLast = StringUtils.hasText(lastName);

        if (!hasFirst && !hasLast)
            return id.toString();
        if (!hasFirst)
            return lastName;
        if (!hasLast)
            return firstName;
        return firstName + " " + lastName;
    }

    public List<Phone> getPhoneNumbers() {
        if (phoneNumbers == null)
            phoneNumbers = new ArrayList<>();
        return phoneNumbers;
    }

    public List<Mail> getEmails() {
        if (emails == null)
            emails = new ArrayList<>();

        return emails;
    }

    public Optional<Mail> getPrimaryEmail() {
        return getEmails()
                .stream()
                .filter(Mail::isValidated)
                .filter(Mail::isPrimary)
                .findFirst();
    }
    
    public Optional<Mail> getPrimaryEmailWithValidateDateCheck() {
        return getEmails()
                .stream()
                .filter(Mail::isPrimary)
                .max(Comparator.comparing(Mail::isValidated));
    }

    public Set<ProviderMapping> getProviderMapping() {
        if (providerMapping == null)
            providerMapping = new HashSet<>();

        return providerMapping;
    }

    public String getPelagoEmail() {
        if (emails == null || emails.isEmpty())
            return null;

        return emails
                .stream()
                .filter(Mail::isValidated)
                .filter(mail -> ContactSource.PELAGO.equals(mail.getSource()))
                .findFirst()
                .map(Mail::getEmail)
                .orElse(null);
    }

    public UUID getUiBusinessUnit() {
        return hostUserInfo != null
                ? hostUserInfo.getUiBusinessUnit()
                : null;
    }

    public Set<UUID> getSignedUpBusinessUnits() {
        if (signedUpBusinessUnits == null)
            signedUpBusinessUnits = new HashSet<>();

        return signedUpBusinessUnits;
    }

    public boolean isUnsigned() {
        final var uiBusinessUnit = this.getUiBusinessUnit();
        return uiBusinessUnit == null
                || !this.getSignedUpBusinessUnits().contains(uiBusinessUnit);
    }

    public boolean hasValidProvider(UUID uiBusinessUnit){
        return this.getProviderMapping()
                .stream()
                .filter(pm -> Objects.equals(pm.getUiBusinessUnit(), uiBusinessUnit))
                .filter(pm -> !pm.getDeprecated())
                .anyMatch(ProviderMapping::getEnabled);
    }

    public boolean hasExploraAccount() {
        return hasAccountFor(EXPLORA_OKTA);
    }

    public boolean hasContemporaryAccount() {
        return hasAccountFor(CONTEMPORARY_ENTRA);
    }

    private boolean hasAccountFor(@NonNull ProvidersKey providersKey) {
        if (providerMapping == null || providerMapping.isEmpty())
            return false;

        return providerMapping
                .stream()
                .filter(Objects::nonNull)
                .map(ProviderMapping::getProviderKey)
                .filter(Objects::nonNull)
                .anyMatch(providersKey::equals);
    }
    
    public void setProviderMapping(Set<ProviderMapping> providerMapping) {
        if (providerMapping == null) {
            this.providerMapping = new HashSet<>();
        } else {
            this.providerMapping = providerMapping.stream()
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
        }
    }

}
