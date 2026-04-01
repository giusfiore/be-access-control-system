package com.msccruises.host.app.acs.services.users.mapper;

import com.msccruises.host.app.acs.config.client.pelago.skill.dto.KnowLanguageDto;
import com.msccruises.host.app.acs.config.client.pelago.staging.rto.PersonalInfoUpdateRto;
import com.msccruises.host.app.acs.entities.user.ProviderMapping;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.contact.Address;
import com.msccruises.host.app.acs.entities.user.contact.Mail;
import com.msccruises.host.app.acs.entities.user.contact.Phone;
import com.msccruises.host.app.acs.entities.user.host.HostUserInfo;
import com.msccruises.host.app.acs.entities.user.host.Position;
import com.msccruises.host.app.acs.entities.user.host.engagement.Engagement;
import com.msccruises.host.app.acs.services.engagement.dto.PersonalInfoUpdateDto;
import com.msccruises.host.app.acs.services.engagement.dto.PersonalInfoUpdateResponseDto;
import com.msccruises.host.app.acs.services.engagement.dto.PersonalInfoUpdateResultDto;
import com.msccruises.host.app.acs.services.links.LinkComposer;
import com.msccruises.host.app.acs.services.users.dto.user.AddressDto;
import com.msccruises.host.app.acs.services.users.dto.user.ApplicantDto;
import com.msccruises.host.app.acs.services.users.dto.user.SelfUserDto;
import com.msccruises.host.app.acs.services.users.dto.user.UserDto;
import com.msccruises.host.app.acs.services.users.dto.user.nested.*;
import com.msccruises.host.app.acs.services.users.location.dto.UserLocationInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

@Mapper(componentModel = "spring")
@SuppressWarnings("java:S6813")
public abstract class UserMapper {
    @Autowired
    protected LinkComposer linkComposer;

    @Mapping(target = "uiUser", source = "id")
    @Mapping(target = "uiEmployee", source = "user.hostUserInfo.uiEmployee")
    @Mapping(target = "employeeId", source = "user.hostUserInfo.employeeId")
    @Mapping(target = "email", qualifiedByName = "getDefaultEmail", source = "user.emails")
    @Mapping(target = "fullName", expression = "java(user.getFullName())")
    @Mapping(target = "firstName", source = "firstName")
    @Mapping(target = "lastName", source = "lastName")
    @Mapping(target = "position", qualifiedByName = "getPosition", source = "user.hostUserInfo")
    public abstract ApplicantDto toApplicantDto(User user);

    @Named("getDefaultEmail")
    protected String getDefaultEmail(List<Mail> emails) {
        if (emails == null || emails.isEmpty())
            return null;

        return emails
                .stream()
                .filter(Mail::isPrimary)
                .findFirst()
                .map(Mail::getEmail)
                .orElse(null);
    }

    @Named("getPosition")
    protected Position getPosition(HostUserInfo hostUserInfo) {
        if (hostUserInfo == null)
            return null;

        final var actualEngagement = hostUserInfo.getActualEngagement();
        final var engagement = actualEngagement != null
                ? actualEngagement
                : hostUserInfo.getLastEngagement();

        if (engagement == null)
            return null;

        return engagement.getPosition();
    }

    @Mapping(target = "uiUser", source = "user.id")
    @Mapping(target = "type", source = "user.userType")
    @Mapping(target = "fullName", expression = "java(user.getFullName())")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "gender", source = "user.gender")
    @Mapping(target = "dateOfBirth", source = "user.dateOfBirth")
    @Mapping(target = "phones", qualifiedByName = "toPhoneNumberDto", source = "user.phoneNumbers")
    @Mapping(target = "mails", qualifiedByName = "toMailDto", source = "user")
    @Mapping(target = "hostUserInfo", source = "user.hostUserInfo")
    @Mapping(target = "lmsEnabled", source = "lmsEnabled")
    @Mapping(target = "identities", source = "user.providerMapping")
    @Mapping(target = "links", expression = "java(linkComposer.compose(user))")
    @Mapping(target = "groups", source = "membership")
    public abstract UserDto toUserDto(User user, Collection<MembershipDto> membership, boolean lmsEnabled);

    @Mapping(target = "uiUser", source = "user.id")
    @Mapping(target = "type", source = "user.userType")
    @Mapping(target = "fullName", expression = "java(user.getFullName())")
    @Mapping(target = "firstName", source = "user.firstName")
    @Mapping(target = "lastName", source = "user.lastName")
    @Mapping(target = "gender", source = "user.gender")
    @Mapping(target = "dateOfBirth", source = "user.dateOfBirth")
    @Mapping(target = "phones", qualifiedByName = "toPhoneNumberDto", source = "user.phoneNumbers")
    @Mapping(target = "address", qualifiedByName = "toAddressDto", source = "user.address")
    @Mapping(target = "mails", qualifiedByName = "toMailDto", source = "user")
    @Mapping(target = "hostUserInfo", expression = "java(toHostUserInfoWithEngagements(user.getHostUserInfo(), newEngagementCounter))")
    @Mapping(target = "lmsEnabled", source = "lmsEnabled")
    @Mapping(target = "docMgmtEnabled", source = "docMgmtEnabled")
    @Mapping(target = "selfEngEnabled", source = "selfEngEnabled")
    @Mapping(target = "travelEnabled", source = "travelEnabled")
    @Mapping(target = "personalDetailsEnabled", source = "personalDetailsEnabled")
    @Mapping(target = "bannerAudience", source = "bannerAudience")
    @Mapping(target = "identities", source = "user.providerMapping")
    @Mapping(target = "links", expression = "java(linkComposer.compose(user))")
    @Mapping(target = "languages", qualifiedByName = "toLanguages", source = "languages")
    @Mapping(target = "locationInfo", source = "locationInfo")
    @Mapping(target = "emails", ignore = true)
    @Mapping(target = "groups", source = "membership")
    public abstract SelfUserDto toSelfUserDto(User user,
                                              List<KnowLanguageDto> languages,
                                              UserLocationInfo locationInfo,
                                              Collection<MembershipDto> membership,
                                              boolean lmsEnabled,
                                              boolean docMgmtEnabled,
                                              boolean selfEngEnabled,
                                              boolean travelEnabled,
                                              boolean personalDetailsEnabled,
                                              int newEngagementCounter,
                                              String bannerAudience);

    @Named("toLanguages")
    protected abstract List<UserLanguageDto> toLanguages(List<KnowLanguageDto> languages);

    @Mapping(target = "language", source = "language.description")
    @Mapping(target = "level", source = "levelLanguage.code")
    @Mapping(target = "levelDescription", source = "levelLanguage.description")
    @Mapping(target = "source", source = "sourceInfo.description")
    protected abstract UserLanguageDto toLanguage(KnowLanguageDto language);

    protected abstract Collection<IdentitiesDto> toIdentities(Set<ProviderMapping> providerMapping);

    @Mapping(target = "providerKey", source = "providerKey")
    @Mapping(target = "externalId", source = "externalId")
    @Mapping(target = "subject", source = "subject")
    protected abstract IdentitiesDto toIdentity(ProviderMapping providerMapping);

    @Mapping(target = "uiEmployee", source = "hostUserInfo.uiEmployee")
    @Mapping(target = "employeeId", source = "hostUserInfo.employeeId")
    @Mapping(target = "engagement", qualifiedByName = "toEngagement", source = "hostUserInfo")
    public abstract HostUserInfoDto toDto(HostUserInfo hostUserInfo);

    @Named("toHostUserInfoWithEngagements")
    protected HostUserInfoDto toHostUserInfoWithEngagements(HostUserInfo hostUserInfo, int newEngagementCounter) {
        if (hostUserInfo == null)
            return null;

        HostUserInfoDto dto = toDto(hostUserInfo);
        dto.setNewEngagementCounter(newEngagementCounter);
        return dto;
    }

    @Named("toEngagement")
    protected EngagementDto toEngagement(HostUserInfo hostUserInfo) {
        if (hostUserInfo == null)
            return null;

        final var actualEngagement = hostUserInfo.getActualEngagement();
        if (actualEngagement == null)
            return null;

        return toDto(actualEngagement);
    }

    @Mapping(target = "uiShip", source = "uiShip")
    @Mapping(target = "shipName", source = "shipName")
    @Mapping(target = "checkOut", source = "checkOut")
    @Mapping(target = "checkIn", source = "checkIn")
    @Mapping(target = "position", source = "position")
    public abstract EngagementDto toDto(Engagement engagement);

    @Named("toAddressDto")
    @Mapping(target = "street", source = "street")
    @Mapping(target = "postalCode", source = "postalCode")
    @Mapping(target = "municipality", source = "municipality")
    @Mapping(target = "region", source = "region")
    @Mapping(target = "country", source = "country")
    public abstract AddressDto toAddressDto(Address address);

    @Named("toMailDto")
    protected List<EmailDto> toMailDto(User user) {
        if (user == null || user.getEmails().isEmpty())
            return List.of();

        return user.getEmails()
                .stream()
                .filter(Objects::nonNull)
                .map(email -> new EmailDto(email.getEmail(), email.getContactType(), email.isPrimary()))
                .toList();
    }

    @Named("toPhoneNumberDto")
    protected List<PhoneNumberDto> toPhoneNumberDto(List<Phone> phones) {
        if (phones == null)
            return Collections.emptyList();

        return phones
                .stream()
                .map(this::toPhoneNumberDto)
                .toList();
    }

    @Mapping(target = "typePhone", source = "type")
    @Mapping(target = "internationalCode", source = "internationalPrefix")
    @Mapping(target = "number", qualifiedByName = "toNumber", source = "phone")
    public abstract PhoneNumberDto toPhoneNumberDto(Phone phone);

    @Named("toNumber")
    protected String toNumber(Phone phone) {
        final var number = phone.getNumber() == null ? "" : phone.getNumber();
        final var areaCode = phone.getAreaCode() == null ? "" : phone.getAreaCode();

        return areaCode + number;
    }

    @Mapping(target = "message", source = "message")
    @Mapping(target = "requiresApproval", source = "requiresApproval")
    @Mapping(target = "nextStep", source = "nextStep")
    public abstract PersonalInfoUpdateResultDto toResultDto(PersonalInfoUpdateResponseDto responseDto);

    @Mapping(target = "uiEmployee", source = "user.hostUserInfo.uiEmployee")
    @Mapping(target = "employeeId", source = "user.hostUserInfo.employeeId")
    @Mapping(target = "uuidManningAgency", source = "request.uuidManningAgency")
    @Mapping(target = "uiEmergencyPhoneContact1", source = "request.uiEmergencyContact1")
    @Mapping(target = "uiEmergencyPhoneContact2", source = "request.uiEmergencyContact2")
    @Mapping(target = "personalInformation.employeeId", source = "request.employeeId")
    @Mapping(target = "personalInformation.uuidManningAgency", source = "request.uuidManningAgency")
    @Mapping(target = "personalInformation.firstName", source = "request.firstName")
    @Mapping(target = "personalInformation.lastName", source = "request.lastName")
    @Mapping(target = "personalInformation.dateOfBirth", source = "request.dateOfBirth")
    @Mapping(target = "personalInformation.countryOfBirth", source = "request.countryOfBirth")
    @Mapping(target = "personalInformation.addressCountry", source = "request.addressCountry")
    @Mapping(target = "personalInformation.addressStreet", source = "request.addressStreet")
    @Mapping(target = "personalInformation.addressMunicipality", source = "request.addressMunicipality")
    @Mapping(target = "personalInformation.addressPostalCode", source = "request.addressPostalCode")
    @Mapping(target = "personalInformation.addressRegion", source = "request.addressRegion")
    @Mapping(target = "personalInformation.personalEmail", source = "request.personalEmail")
    @Mapping(target = "personalInformation.gender", source = "request.gender")
    @Mapping(target = "personalInformation.landLinePhoneNumberPrefix", source = "request.landLinePhoneNumberPrefix")
    @Mapping(target = "personalInformation.landLinePhoneNumber", source = "request.landLinePhoneNumber")
    @Mapping(target = "personalInformation.mobilePhoneNumber", source = "request.mobilePhoneNumber")
    @Mapping(target = "personalInformation.mobilePhoneNumberPrefix", source = "request.mobilePhoneNumberPrefix")
    @Mapping(target = "personalInformation.emergencyContact1Name", source = "request.emergencyContact1Name")
    @Mapping(target = "personalInformation.emergencyContact1Relationship", source = "request.emergencyContact1Relationship")
    @Mapping(target = "personalInformation.emergencyContact1Prefix", source = "request.emergencyContact1Prefix")
    @Mapping(target = "personalInformation.emergencyContact1Number", source = "request.emergencyContact1Number")
    @Mapping(target = "personalInformation.emergencyContact2Name", source = "request.emergencyContact2Name")
    @Mapping(target = "personalInformation.emergencyContact2Relationship", source = "request.emergencyContact2Relationship")
    @Mapping(target = "personalInformation.emergencyContact2Prefix", source = "request.emergencyContact2Prefix")
    @Mapping(target = "personalInformation.emergencyContact2Number", source = "request.emergencyContact2Number")
    public abstract PersonalInfoUpdateRto toPersonalInfoUpdateRto(PersonalInfoUpdateDto request, User user);
}