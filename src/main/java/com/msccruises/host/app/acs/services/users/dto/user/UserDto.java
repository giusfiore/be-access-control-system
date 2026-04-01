package com.msccruises.host.app.acs.services.users.dto.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.msccruises.host.app.acs.services.users.dto.user.nested.*;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.Collection;

@Getter
@Setter
@NoArgsConstructor
public class UserDto extends MinimalUserDto {
    @Schema(description = "State if the user is active or not", example = "123456")
    private Boolean isActive;

    @Schema(description = "The type of the user", example = "HOST")
    private PrincipalType type;

    @Schema(description = "First name of the entity", example = "John")
    private String firstName;

    @Schema(description = "Last name of the entity", example = "Doe")
    private String lastName;

    @Schema(description = "Date of birth of the user", example = "1990-01-01")
    private LocalDate dateOfBirth;

    @Schema(description = "Gender of the user", example = "Man")
    private String gender;

    @Schema(description = "Address of the user")
    private AddressDto address;

    @Schema(description = "List of emails of the user")
    private Collection<EmailDto> mails;

    @Schema(description = "List of emails of the user")
    private Collection<PhoneNumberDto> phones;

    @Schema(description = "Provide information about the position of the user")
    private Collection<IdentitiesDto> identities;

    @Schema(description = "Provide information about the position of the user")
    private Collection<MembershipDto> groups;

    @Schema(description = "Provide information about user that are also host")
    private HostUserInfoDto hostUserInfo;

    @Schema(description = "LMS functionalities are enabled rfor the user",
            example = "true")
    private boolean lmsEnabled = true;
    
    @Schema(description = "Document managament functionalities are enabled rfor the user",
            example = "true")
    private boolean docMgmtEnabled = true;
    
    @Schema(description = "Self engagement functionalities are enabled rfor the user",
            example = "true")
    private boolean selfEngEnabled = true;
    
    @Schema(description = "My Travel functionalities are enabled rfor the user",
            example = "true")
    private boolean travelEnabled = true;

    @Schema(description = "Personal details functionalities are enabled rfor the user",
            example = "true")
    private boolean personalDetailsEnabled = true;

    @JsonProperty("_links")
    @Schema(description = "Provide information about the action that can be taken")
    private Collection<LinksDto> links;
    
    private String bannerAudience = null;
}
