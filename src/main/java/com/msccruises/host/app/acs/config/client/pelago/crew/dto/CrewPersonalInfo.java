package com.msccruises.host.app.acs.config.client.pelago.crew.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CrewPersonalInfo {

	private Integer code;
	private String severity;
	private String msgCode;
	private String message;
	private LocalDateTime timestamp;
	private EmployeeResult result;

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public static class EmployeeResult {
		private String uiEmployee;
		private String firstName;
		private String lastName;
		private Integer mscCode;
		private String hrStatus;
		private String hrPool;
		private LocalDate dob;
		private Integer age;
		private CountryOB countryOB;
		private Nationality nationality;
		private ManningAgency manningAgency;
		private String uiPositionHistory;
		private String uiShip;
		private String jobTitle;
		private String ship;
		private String placeOfBirth;
		private String taxCode;
		private Integer countHire;
		private String uiBusinessUnit;

	}

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public static class CountryOB {
		private Integer pkCountry;
		private String uiCountry;
		private ClusterNationDto clusterNationDto;
		private String description;
		private String iso2;
		private String iso3;

	}

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ClusterNationDto {
		private String uiClusternation;
		private String description;

	}

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Nationality {
		private String uiDocument;
		private String uiCountryNat;
		private String main;
		private String description;

	}

	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ManningAgency {
		private Integer pkManningAgency;
		private String uiManningAgency;
		private String description;
		private Boolean resourceFiltering;
		private Boolean isActive;

	}

}