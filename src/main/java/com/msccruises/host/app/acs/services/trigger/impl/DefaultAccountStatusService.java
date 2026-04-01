package com.msccruises.host.app.acs.services.trigger.impl;

import com.msccruises.host.app.acs.config.client.iga.IgaProxy;
import com.msccruises.host.app.acs.entities.user.ProviderMapping;
import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.services.job.JobExecutionResult;
import com.msccruises.host.app.acs.services.job.JobTriggerService;
import com.msccruises.host.app.acs.services.trigger.AccountStatusService;
import com.msccruises.host.app.acs.services.trigger.dto.Eligibility;
import com.msccruises.host.app.acs.services.trigger.dto.HostAppIdentityStatusDto;
import com.msccruises.host.app.acs.services.trigger.dto.HostAppStatus;
import com.msccruises.host.app.acs.services.trigger.dto.IdpStatus;
import com.msccruises.host.app.commons.error.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneOffset;

import static com.msccruises.host.app.acs.Constant.CONTEMPORARY_UI;

@Slf4j
@Service
public class DefaultAccountStatusService implements AccountStatusService {

    private final JobTriggerService jobTriggerService;
    private final UserRepository userRepository;
    private final IgaProxy igaProxy;

    public DefaultAccountStatusService(JobTriggerService jobTriggerService,
                                       UserRepository userRepository,
                                       IgaProxy igaProxy) {
        this.jobTriggerService = jobTriggerService;
        this.userRepository = userRepository;
        this.igaProxy = igaProxy;
    }

    private static Boolean getWasFoundInJob(Integer employeeId, JobExecutionResult jobExecutionResult) {
        final var jobExecution = jobExecutionResult.getJobExecution();
        return (Boolean) jobExecution
                .getStepExecutions()
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No step executions found for job execution: " + jobExecution.getId()))
                .getExecutionContext()
                .get(employeeId.toString());
    }

    @Override
    public HostAppIdentityStatusDto getStatus(Integer employeeId) {
        try {
            log.info("Starting job with employeeId: {}", employeeId);
            final var jobExecutionResult = jobTriggerService.triggerIdpJob(CONTEMPORARY_UI, employeeId);
            log.info("Job started successfully for employeeId: {}", employeeId);

            final var wasFoundInJob = getWasFoundInJob(employeeId, jobExecutionResult);

            final var user = userRepository
                    .findByEmployeeId(employeeId)
                    .orElse(null);

            if (Boolean.TRUE.equals(wasFoundInJob))
                return createStatusDto(user, employeeId);

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                throw new ServiceException(
                        "Failed to wait for job to complete",
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        e,
                        "Failed to wait for job to complete");
            }

            final var updatedUser = userRepository
                    .findByEmployeeId(employeeId)
                    .orElse(null);

            return createStatusDto(updatedUser, employeeId);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to start job for employeeId: {}", employeeId, e);
            throw new ServiceException(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, e, "Failed to start job for employeeId: " + employeeId);
        }
    }

    private HostAppIdentityStatusDto createStatusDto(User user, Integer employeeId) {
        return new HostAppIdentityStatusDto(
                computeEligibility(employeeId),
                user == null ? HostAppStatus.notPropagated() : HostAppStatus.propagated(),
                user == null ? IdpStatus.notPresent() : computeIdp(user));
    }

    private IdpStatus computeIdp(User user) {
        return user.getProviderMapping().stream()
                .filter(pm -> ProvidersKey.CONTEMPORARY_ENTRA.getKey().equals(pm.getProviderKey().getKey()) && !Boolean.TRUE.equals(pm.getDeprecated()))
                .findFirst()
                .map(this::computeIdp)
                .orElse(IdpStatus.notPresent());
    }

    private IdpStatus computeIdp(ProviderMapping providerMapping) {
        final var enabled = providerMapping.getEnabled();
        if (!Boolean.TRUE.equals(enabled))
            return IdpStatus.notActive();

        var lastPasswordChange = providerMapping.getLastPasswordChange();
        final var resetPasswordBound = LocalDate.now().minusMonths(6).atStartOfDay().toInstant(ZoneOffset.UTC);
        if (lastPasswordChange == null || lastPasswordChange.isBefore(resetPasswordBound))
            return IdpStatus.suspended();

        return IdpStatus.active();
    }

    private Eligibility computeEligibility(Integer employeeId) {
        try {
            final var igaId = igaProxy.getIgaIdByEmployeeId(employeeId);
            if (igaId == null)
                return Eligibility.notEligible();
            else
                return Eligibility.eligible();
        } catch (Exception e) {
            return Eligibility.unknown();
        }
    }
}
