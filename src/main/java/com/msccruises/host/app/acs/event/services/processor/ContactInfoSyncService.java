package com.msccruises.host.app.acs.event.services.processor;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.contact.*;
import com.msccruises.host.app.acs.event.services.contract.SyncProcessor;
import com.msccruises.host.app.acs.event.services.contract.dto.Action;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncChange;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncRequest;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncResult;
import com.msccruises.host.app.acs.event.services.processor.utils.SyncUtils;
import com.msccruises.hr.messaging.contract.contact.ContactInfoEvent;
import com.msccruises.hr.messaging.contract.contact.ContactInfoEventWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.msccruises.host.app.acs.utils.TimeUtils.toInstant;

@Slf4j
@Component
public class ContactInfoSyncService implements SyncProcessor<User, ContactInfoEventWrapper> {
    public static final Integer PERSONAL_ID = 1;
    public static final Integer HOME_ID = 3;
    public static final Integer MOBILE_ID = 1;

    private static boolean isMobileOrHome(ContactInfoEvent.PhoneContact phone) {
        return HOME_ID.equals(phone.getPhoneType().getId()) ||
                MOBILE_ID.equals(phone.getPhoneType().getId());
    }

    private static boolean isPersonal(ContactInfoEvent.PhoneContact phone) {
        return PERSONAL_ID.equals(phone.getContactRelation().getId());
    }

    @NonNull
    @Override
    public SyncResult<User> apply(@NonNull SyncRequest<User, ContactInfoEventWrapper> syncRequest) {
        final var user = syncRequest.entity();
        final var event = syncRequest.event().getPayload();

        final var phoneContact = event.getPhoneContact();
        final var phoneChanges = updatePhoneContact(user, phoneContact);
        final var changes = new ArrayList<>(phoneChanges);

        final var emailContact = event.getEmailContact();
        final var emailChanges = updateEmailContact(user, emailContact);
        changes.addAll(emailChanges);

        final var addressContact = event.getResidentialAddress();
        final var addressChanges = updateAddressContact(user, addressContact);
        changes.addAll(addressChanges);

        return new SyncResult<>(user, changes);
    }

    private List<SyncChange> updateAddressContact(User user, ContactInfoEvent.ResidentialAddress eventAddress) {
        if (eventAddress == null)
            return List.of();

        final var userAddress = user.getAddress() == null
                ? createEmptyAddress(user)
                : user.getAddress();

        final var changes = new ArrayList<SyncChange>();

        final var streetChange = SyncUtils.compareAndGetMessage(
                "address.street",
                userAddress.getStreet(),
                eventAddress.getStreet());
        if (streetChange != null) {
            userAddress.setStreet(eventAddress.getStreet());
            changes.add(streetChange);
        }

        final var postalCodeChange = SyncUtils.compareAndGetMessage(
                "address.postalCode",
                userAddress.getPostalCode(),
                eventAddress.getPostalCode());
        if (postalCodeChange != null) {
            userAddress.setPostalCode(eventAddress.getPostalCode());
            changes.add(postalCodeChange);
        }

        final var municipalityChange = SyncUtils.compareAndGetMessage(
                "address.municipality",
                userAddress.getMunicipality(),
                eventAddress.getMunicipality());
        if (municipalityChange != null) {
            userAddress.setMunicipality(eventAddress.getMunicipality());
            changes.add(municipalityChange);
        }

        final var regionChange = SyncUtils.compareAndGetMessage(
                "address.region",
                userAddress.getRegion(),
                eventAddress.getState());
        if (regionChange != null) {
            userAddress.setRegion(eventAddress.getState());
            changes.add(regionChange);
        }

        final var countryChange = SyncUtils.compareAndGetMessage(
                "address.country",
                userAddress.getCountry(),
                eventAddress.getCountry());
        if (countryChange != null) {
            userAddress.setCountry(eventAddress.getCountry());
            changes.add(countryChange);
        }

        return changes;
    }

    @NonNull
    private Address createEmptyAddress(User user) {
        user.setAddress(new Address());
        return user.getAddress();
    }

    private static List<ContactInfoEvent.PhoneContact> getCleanedPhoneContacts(Collection<ContactInfoEvent.PhoneContact> phoneContacts) {
        return (phoneContacts == null ? new ArrayList<ContactInfoEvent.PhoneContact>() : phoneContacts)
                .stream()
                .filter(phone -> phone.getContactRelation() != null)
                .filter(phone -> phone.getPhoneType() != null)
                .filter(phone -> phone.getPhoneType().getId() != null)
                .filter(ContactInfoSyncService::isPersonal)
                .filter(ContactInfoSyncService::isMobileOrHome)
                .toList();
    }

    private static Phone getPhoneNumber(ContactInfoEvent.PhoneContact pelagoPhone, List<Phone> phoneNumbers) {
        return phoneNumbers
                .stream()
                .filter(phone -> pelagoPhone.getUiPhoneContact().equals(phone.getPelagoKey()))
                .findFirst()
                .orElseGet(() -> {
                    final var newPhone = new Phone(pelagoPhone.getUiPhoneContact());
                    phoneNumbers.add(newPhone);
                    return newPhone;
                });
    }

    private List<SyncChange> updateEmailContact(User user, ContactInfoEvent.EmailContact emailContact) {
        if (emailContact == null || !Objects.equals(emailContact.getContactRelation().getId(), PERSONAL_ID))
            return List.of();

        final var personalEmail = user.getEmails()
                .stream()
                .filter(email -> ContactSource.PELAGO.equals(email.getSource()))
                .findFirst()
                .orElseGet(() -> {
                    final var mail = new Mail(ContactType.PERSONAL, ContactSource.PELAGO);
                    user.getEmails().add(mail);
                    return mail;
                });

        final var changes = new ArrayList<SyncChange>();

        final var emailChange = SyncUtils.compareAndGetMessage(
                "entity.email",
                personalEmail.getEmail(),
                emailContact.getEmail());
        if (emailChange != null) {
            personalEmail.setEmail(emailContact.getEmail());
            changes.add(emailChange);
        }

        final var validatedChange = SyncUtils.compareAndGetMessage(
                "entity.emailValidated",
                personalEmail.getValidationDate(),
                emailContact.getEmailValidationDate());
        if (validatedChange != null) {
            personalEmail.setValidationDate(toInstant(emailContact.getEmailValidationDate()));
            changes.add(validatedChange);
        }

        return changes;
    }

    private List<SyncChange> updatePhoneContact(User user, Collection<ContactInfoEvent.PhoneContact> phoneContacts) {
        final var changes = new ArrayList<SyncChange>();

        final var pelagoNumbers = getCleanedPhoneContacts(phoneContacts);
        final var phoneNumbers = user.getPhoneNumbers();

        for (var pelagoPhone : pelagoNumbers) {
            final var pelagoPhoneType = PhoneType.from(pelagoPhone.getPhoneType().getId());
            if (pelagoPhoneType == null)
                continue;

            final var phoneNumber = getPhoneNumber(pelagoPhone, phoneNumbers);

            final var typeChange = SyncUtils.compareAndGetMessage(
                    "entity.phoneNumber[].type",
                    phoneNumber.getType(),
                    pelagoPhoneType);
            if (typeChange != null) {
                phoneNumber.setType(pelagoPhoneType);
                changes.add(typeChange);
            }

            final var internationalCode = pelagoPhone.getInternationalCode() == null
                    ? null
                    : pelagoPhone.getInternationalCode().getCode();
            final var internationalCodeChange = SyncUtils.compareAndGetMessage(
                    "entity.phoneNumber[].internationalPrefix",
                    phoneNumber.getInternationalPrefix(),
                    internationalCode);
            if (internationalCodeChange != null) {
                phoneNumber.setInternationalPrefix(internationalCode);
                changes.add(internationalCodeChange);
            }

            final var areaCodeChange = SyncUtils.compareAndGetMessage(
                    "entity.phoneNumber[].areaCode",
                    phoneNumber.getAreaCode(),
                    null);
            if (areaCodeChange != null) {
                phoneNumber.setAreaCode(null);
                changes.add(areaCodeChange);
            }

            final var numberChange = SyncUtils.compareAndGetMessage(
                    "entity.phoneNumber[].number",
                    phoneNumber.getAreaCode(),
                    pelagoPhone.getNumber());
            if (numberChange != null) {
                phoneNumber.setNumber(pelagoPhone.getNumber());
                changes.add(numberChange);
            }
        }

        final var pelagoKey = pelagoNumbers
                .stream()
                .map(ContactInfoEvent.PhoneContact::getUiPhoneContact)
                .collect(Collectors.toSet());

        phoneNumbers.removeIf(localPhone -> {
            if (pelagoKey.contains(localPhone.getPelagoKey()))
                return false;

            changes.add(new SyncChange("entity.phoneNumber", Action.DELETE, localPhone, null));
            return true;
        });

        return changes;
    }
}
