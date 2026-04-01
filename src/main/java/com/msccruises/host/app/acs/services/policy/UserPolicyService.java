package com.msccruises.host.app.acs.services.policy;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Set;
import java.util.UUID;

import org.springframework.context.annotation.Configuration;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;

import com.msccruises.host.app.acs.config.client.pelago.crew.CrewProxy;
import com.msccruises.host.app.acs.config.client.pelago.crew.dto.CrewPersonalInfo;
import com.msccruises.host.app.acs.config.client.pelago.crew.dto.CrewPersonalInfo.EmployeeResult;
import com.msccruises.host.app.acs.entities.policy.GlobalPolicy;
import com.msccruises.host.app.acs.entities.policy.KnownPolicy;
import com.msccruises.host.app.acs.entities.policy.UserPolicy;
import com.msccruises.host.app.acs.entities.policy.UserPolicyRepository;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.host.engagement.EngagementStatus;

import lombok.AllArgsConstructor;

@Configuration
@AllArgsConstructor
public class UserPolicyService {
	
    private final UserPolicyRepository userPolicyRepository;
    private final CrewProxy crewProxy;
    
    
    public boolean isPolicyEnabled(User user, KnownPolicy knownPolicy) {
        final var policy = userPolicyRepository.getKnownPolicyOrDefault(knownPolicy);
        if (GlobalPolicy.ENABLED.equals(policy.getGlobalPolicy()))
            return true;
        else if (GlobalPolicy.DISABLED.equals(policy.getGlobalPolicy()))
            return false;
        else
            return checkCustomPolicy(user, policy);
    }

    private boolean checkCustomPolicy(@NonNull User user, @NonNull UserPolicy policy) {
        if (policy.isShipRestrictionEnabled() && !isUserShipAllowed(user, policy.getEnabledShip()))
            return false;

        if (policy.isJobRestrictionEnabled() && !isUserJobAllowed(user, policy.getEnabledJob()))
            return false;

        return !policy.isEmployeeIdRestrictionEnabled() || isUserEmployeeIdAllowed(user, policy.getEnabledEmployeeId());
    }

    private boolean isUserEmployeeIdAllowed(@NonNull User user, @NonNull Set<Integer> enabledEmployeeId) {
        final var hostUserInfo = user.getHostUserInfo();
        if (hostUserInfo == null)
            return false;

        final var employeeId = hostUserInfo.getEmployeeId();
        if (employeeId == null)
            return false;

        return enabledEmployeeId.contains(employeeId);
    }

    private boolean isUserJobAllowed(@NonNull User user, @NonNull Set<UUID> enabledJob) {
        final var hostUserInfo = user.getHostUserInfo();
        if (hostUserInfo == null)
            return false;

        final var actualEngagement = hostUserInfo.getActualEngagement();
        if (actualEngagement == null)
            return false;

        final var position = actualEngagement.getPosition();
        if (position == null)
            return false;

        final var uiJob = position.getUiJob();
        if (uiJob == null)
            return false;

        return enabledJob.contains(uiJob);
    }

    private boolean isUserShipAllowed(@NonNull User user, @NonNull Set<UUID> enabledShip) {
        final var hostUserInfo = user.getHostUserInfo();
        if (hostUserInfo == null)
            return false;

        final var actualEngagement = hostUserInfo.getActualEngagement();
        if (actualEngagement == null)
            return false;

        final var uiShip = actualEngagement.getUiShip();
        if (uiShip == null)
            return false;

        return enabledShip.contains(uiShip);
    }

	public boolean isNewPolicyEnabled(User user, KnownPolicy knownPolicy) {
		final var policy = userPolicyRepository.getKnownPolicyOrDefault(knownPolicy);
		if (GlobalPolicy.ENABLED.equals(policy.getGlobalPolicy()))
			return true;
		else if (GlobalPolicy.DISABLED.equals(policy.getGlobalPolicy()))
			return false;
		else {
			return checkCustomPolicyNew(user, policy);
		}

	}

	//Custom Policy Document Management
	private boolean checkCustomPolicyNew(User user, UserPolicy policy) {

		boolean userEmployeeIdAllowed = policy.isEmployeeIdRestrictionEnabled();	
		if (policy.isEmployeeIdRestrictionEnabled()) 
			userEmployeeIdAllowed = isUserEmployeeIdAllowed(user, policy.getEnabledEmployeeId());
		
		boolean shipAllowed = policy.isShipRestrictionEnabled();		
		if (policy.isShipRestrictionEnabled())
			 shipAllowed = isUserShipAllowed(user, policy.getEnabledShip());
		
		boolean userJobAllowed = policy.isJobRestrictionEnabled();
		if (policy.isJobRestrictionEnabled())
			userJobAllowed = isUserJobAllowed(user, policy.getEnabledJob());
		
		// Call Crew Personal Info only if needed
		EmployeeResult crewInfo = null;
		if (policy.isManningAgencyRestrictionEnabled() || policy.isNationalityRestrictionEnabled()) {
			crewInfo = getPersonalInfo(user);
		}
		
		boolean manningAgencyAllowed = policy.isManningAgencyRestrictionEnabled();
		if (policy.isManningAgencyRestrictionEnabled())
			 manningAgencyAllowed = isManningAgencyAllowed(user, crewInfo,  policy.getEnabledManningAgency());
		
		boolean nationalityAllowed = policy.isNationalityRestrictionEnabled();
	    if (policy.isNationalityRestrictionEnabled())
	    	nationalityAllowed = isNationalityAllowed(user, crewInfo, policy.getEnabledNationality());
	    
	    boolean engagementAllowed = policy.isEngagementRestrictionEnabled();
		if (policy.isEngagementRestrictionEnabled())
			engagementAllowed = isEngagementAllowed(user, policy.getEngagementFutureMonths());
		
		return (userEmployeeIdAllowed || shipAllowed || userJobAllowed || manningAgencyAllowed || nationalityAllowed || engagementAllowed);
	}
	
	
	public EmployeeResult getPersonalInfo(User user) {
		try {
			ResponseEntity<CrewPersonalInfo> response = crewProxy
					.personalInfo(user.getHostUserInfo().getUiEmployee());

			if (response == null || response.getBody() == null || response.getBody().getResult() == null) {
				return null;							
			}
			
			return response.getBody().getResult();
			
		} catch (Exception e) {
			return null;
		}
	}
	
	
	// Check Engagement allowed
	public boolean isEngagementAllowed(User user, Integer referenceMonth) {
		LocalDate today = LocalDate.now();

		final var hostUserInfo = user.getHostUserInfo();
		if (hostUserInfo == null)
			return false;

		final var engagements = hostUserInfo.getEngagements();
		if (engagements == null)
			return false;

		for (var engagement : engagements) {
			LocalDate checkIn = engagement.getCheckIn();
			LocalDate checkOut = engagement.getCheckOut(); // assume it exists; could be null

			// If the start date is missing, skip this engagement (do not invalidate
			// everything)
			if (checkIn == null)
				continue;

			// We consider an engagement "future or ongoing" if:
			// - it has checkOut != null and checkOut > today (ends in the future), or
			// - it has checkOut == null and checkIn > today (open-ended starting in the
			// future)
			boolean isFutureOrOngoing = (checkOut != null) ? checkOut.isAfter(today) : checkIn.isAfter(today);
			if (!isFutureOrOngoing)
				continue;

			// ACCEPTED or PROPOSAL status required
			var status = engagement.getStatus();
			boolean isStatusAcceptedOrProposal = status != null && (status.equals(EngagementStatus.PROPOSAL)
					|| status.equals(EngagementStatus.ACCEPTED) || status.equals(EngagementStatus.ONBOARD));
			if (!isStatusAcceptedOrProposal)
				continue;

			// Iterate over the months between checkIn and checkOut (or up to a threshold if
			// checkOut is null)
			YearMonth startYm = YearMonth.from(checkIn);
			YearMonth endYm = (checkOut != null) ? YearMonth.from(checkOut) : startYm.plusYears(5); 

			for (YearMonth ym = startYm; !ym.isAfter(endYm); ym = ym.plusMonths(1)) {
				if (ym.getMonthValue() == referenceMonth) {
					// Verify that the month contains at least one day after "today".
					// If the last day of the month is after today, then a valid day exists in that
					// month.
					LocalDate monthEnd = ym.atEndOfMonth();
					if (monthEnd.isAfter(today)) {
						return true;
					}
				}
			}
		}
		return false;
	}

	// Check nationality allowed
	private boolean isNationalityAllowed(User user, EmployeeResult crewInfo, Set<UUID> enabledNationality) {
		final var hostUserInfo = user.getHostUserInfo();
		if (hostUserInfo == null)
			return false;

		if (crewInfo == null || crewInfo.getNationality() == null || crewInfo.getNationality().getUiCountryNat() == null)
			return false;

		return enabledNationality.contains(UUID.fromString(crewInfo.getNationality().getUiCountryNat()));
	}

	// Check Manning Agency allowed
	private boolean isManningAgencyAllowed(User user, EmployeeResult crewInfo, Set<UUID> enabledManningAgency) {

		final var hostUserInfo = user.getHostUserInfo();
		if (hostUserInfo == null)
			return false;

		if (crewInfo == null || crewInfo.getManningAgency() == null || crewInfo.getManningAgency().getUiManningAgency() == null)
			return false;

		return enabledManningAgency.contains(UUID.fromString(crewInfo.getManningAgency().getUiManningAgency()));
	}
}
