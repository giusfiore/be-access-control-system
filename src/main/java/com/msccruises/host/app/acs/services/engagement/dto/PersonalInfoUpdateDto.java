package com.msccruises.host.app.acs.services.engagement.dto;

import com.msccruises.host.app.acs.common.enums.GenderEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class PersonalInfoUpdateDto {
    private String employeeId;
    private UUID uuidManningAgency;

    @Schema(description = "Either name or surname is required")
    private String firstName; // o nome o cognome obbligatori (almeno uno), lettere+numeri, max 60

    @Schema(description = "Either name or surname is required")
    private String lastName; // lettere+numeri, max 60

    @Schema(description = "Date of birth of the user", example = "1990-01-01")
    private LocalDate dateOfBirth;

    @Schema(description = "Country of birth in ISO3 format", example = "USA")
    private String countryOfBirth; // iso3

    // ------------ Address fields ------------

    @Schema(description = "Address country in ISO3 format", example = "USA")
    private String addressCountry; // iso3 (stesso endpoint country)
    @Schema(description = "Street address", example = "123 Main St")
    private String addressStreet; // tutto, ma evitare sql injection, max 60
    @Schema(description = "Municipality of the address", example = "Springfield")
    private String addressMunicipality; // solo letterw max 100
    @Schema(description = "Postal code of the address", example = "12345")
    private String addressPostalCode; // lettere+numeri max 10
    @Schema(description = "Region identifier for the address", example = "550e8400-e29b-41d4-a716-446655440000")
    private UUID addressRegion;
    // ------------------------------------------

    @Schema(description = "Personal email address", example = "1234@gmial.com")
    private String personalEmail; // format email, max 50

    private GenderEnum gender;

    private String landLinePhoneNumberPrefix;
    private String landLinePhoneNumber; // numeri max 20

    private String mobilePhoneNumber; // numeri max 20
    private String mobilePhoneNumberPrefix;


    private UUID uiEmergencyContact1;
    private String emergencyContact1Name; // lettere max 255
    private String emergencyContact1Relationship;
    private String emergencyContact1Prefix;
    private String emergencyContact1Number;

    private UUID uiEmergencyContact2;
    private String emergencyContact2Name; // lettere max 255
    private String emergencyContact2Relationship;
    private String emergencyContact2Prefix;
    private String emergencyContact2Number;

}
