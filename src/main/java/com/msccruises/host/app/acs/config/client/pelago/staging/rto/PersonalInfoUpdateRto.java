package com.msccruises.host.app.acs.config.client.pelago.staging.rto;

import com.msccruises.host.app.acs.common.enums.GenderEnum;
import lombok.Data;

import java.time.LocalDate;
import java.util.UUID;

@Data
public class PersonalInfoUpdateRto {
    private ResourceTypeEnum resourceType = ResourceTypeEnum.EMPLOYEEPERSONALDATA;
    private UUID uiEmployee;
    private Integer employeeId;
    private UUID uuidManningAgency;
    private UUID uiEmergencyPhoneContact1;
    private UUID uiEmergencyPhoneContact2;
    private PersonalInfoChangesDto personalInformation;

    @Data
    public static class PersonalInfoChangesDto {
        private Integer employeeId;
        private UUID uuidManningAgency;
        private String firstName; // o nome o cognome obbligatori (almeno uno), lettere+numeri, max 60

        private String lastName; // lettere+numeri, max 60

        private LocalDate dateOfBirth;

        private String countryOfBirth; // iso3

        // ------------ Address fields ------------
        private String addressCountry; // iso3 (stesso endpoint country)
        private String addressStreet; // tutto, ma evitare sql injection, max 60
        private String addressMunicipality; // solo letterw max 100
        private String addressPostalCode; // lettere+numeri max 10
        private UUID addressRegion;

        private String personalEmail; // format email, max 50

        private GenderEnum gender;

        private String landLinePhoneNumberPrefix; // pk int
        private String landLinePhoneNumber; // numeri max 20

        private String mobilePhoneNumber; // numeri max 20
        private String mobilePhoneNumberPrefix; // pk int

        private String emergencyContact1Name; // lettere max 255
        private String emergencyContact1Relationship; // pk int
        private String emergencyContact1Prefix; // pk int
        private String emergencyContact1Number;

        private String emergencyContact2Name; // lettere max 255
        private String emergencyContact2Relationship; // pk int
        private String emergencyContact2Prefix; // pk int
        private String emergencyContact2Number;
    }


}
