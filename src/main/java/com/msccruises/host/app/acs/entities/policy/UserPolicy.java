package com.msccruises.host.app.acs.entities.policy;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import javax.persistence.Id;

import org.springframework.data.mongodb.core.mapping.Document;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Document
@NoArgsConstructor
@AllArgsConstructor
public class UserPolicy {
	
    @Id
    private KnownPolicy name;
    private GlobalPolicy globalPolicy;
    private boolean shipRestrictionEnabled;
    private boolean jobRestrictionEnabled;
    private boolean employeeIdRestrictionEnabled;   
    private boolean manningAgencyRestrictionEnabled;
    private boolean nationalityRestrictionEnabled;
    private boolean engagementRestrictionEnabled; 
    private Set<UUID> enabledShip;
    private Set<UUID> enabledJob;
    private Set<UUID> enabledManningAgency;
    private Set<UUID> enabledNationality;
    private Integer engagementFutureMonths;
    private Set<Integer> enabledEmployeeId;

    public static UserPolicy missing() {
        final var userPolicy = new UserPolicy();

        userPolicy.setGlobalPolicy(GlobalPolicy.ENABLED);

        return userPolicy;
    }

    public Set<UUID> getEnabledShip() {
        if (enabledShip == null)
            enabledShip = new HashSet<>();
        return enabledShip;
    }

    public Set<UUID> getEnabledJob() {
        if (enabledJob == null)
            enabledJob = new HashSet<>();
        return enabledJob;
    }

    public Set<Integer> getEnabledEmployeeId() {
        if (enabledEmployeeId == null)
            enabledEmployeeId = new HashSet<>();
        return enabledEmployeeId;
    }
    
    public Set<UUID> getEnabledManningAgency() {
        if (enabledManningAgency == null)
        	enabledManningAgency = new HashSet<>();
        return enabledManningAgency;
    }
    
    public Set<UUID> getEnabledNationality() {
        if (enabledNationality == null)
        	enabledNationality = new HashSet<>();
        return enabledNationality;
    }
    
    public Integer getEngagementFutureMonths() {
        if (engagementFutureMonths == null)
        	engagementFutureMonths = 3;
        return engagementFutureMonths;
    }
}
