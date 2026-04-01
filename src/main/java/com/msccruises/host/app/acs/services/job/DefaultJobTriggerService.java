package com.msccruises.host.app.acs.services.job;

import com.msccruises.host.app.acs.job.adapter.Member;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.scope.context.JobSynchronizationManager;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Scope;
import org.springframework.context.annotation.ScopedProxyMode;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.msccruises.host.app.acs.Constant.EXPLORA_UI;

@Slf4j
@Component
@Scope(proxyMode = ScopedProxyMode.TARGET_CLASS)
public class DefaultJobTriggerService implements JobTriggerService {
    private final JobLauncher jobLauncher;
    private final Job entraJob;
    private final Job oktaJob;
    private final Job oktaUpdateIdpJob;
    private final Job idpSyncJob;

    public DefaultJobTriggerService(JobLauncher jobLauncher,
                                    @Qualifier("entraSingleMemberIntegrationJob") Job entraJob,
                                    @Qualifier("oktaSingleMemberIntegrationJob") Job oktaJob,
                                    @Qualifier("oktaUpdateIdpTriggeredIntegrationJob") Job oktaUpdateIdpJob,
                                    @Qualifier("integrationJob") Job idpSyncJob) {
        this.entraJob = entraJob;
        this.oktaJob = oktaJob;
        this.oktaUpdateIdpJob = oktaUpdateIdpJob;
        this.idpSyncJob = idpSyncJob;
        this.jobLauncher = jobLauncher;
    }

    @Override
    public CompletableFuture<JobExecutionResult> triggerIdpJob() {
        final var jobParametersBuilder = new JobParametersBuilder();
        return CompletableFuture
                .supplyAsync(() -> launchJob(jobParametersBuilder, "integrationJob", idpSyncJob));
    }

    @Override
    public JobExecutionResult triggerIdpJob(@NonNull UUID uiBusinessUnit, @NonNull Integer employeeId) {
        final var jobParametersBuilder = new JobParametersBuilder()
                .addLong("employeeId", Long.valueOf(employeeId));

        if (EXPLORA_UI.equals(uiBusinessUnit))
            return launchJob(jobParametersBuilder, "okta-job", oktaJob);
        else
            return launchJob(jobParametersBuilder, "entra-job", entraJob);
    }

    @Override
    public JobExecutionResult triggerIdpJob(@NonNull UUID uiBusinessUnit, @NonNull Member simpleMember) {
        final var lastPasswordChangeDateTime = simpleMember.getLastPasswordChangeDateTime();
        final var dateTime = lastPasswordChangeDateTime == null
                ? LocalDateTime.MIN
                : LocalDateTime.ofInstant(lastPasswordChangeDateTime, ZoneOffset.UTC);

        final var jobParametersBuilder = new JobParametersBuilder()
                .addString("id", simpleMember.getId())
                .addString("userPrincipalName", simpleMember.getUserPrincipalName())
                .addLong("employeeId", simpleMember.getEmployeeId().longValue())
                .addString("accountEnabled", Boolean.toString(simpleMember.getAccountEnabled()))
                .addLocalDateTime("lastPasswordChangeDateTime", dateTime)
                .addString("businessUnitUUID", simpleMember.getBusinessUnitUUID().toString())
                .addString("providersKey", simpleMember.getProvidersKey().getKey());

        if (EXPLORA_UI.equals(uiBusinessUnit))
            return launchJob(jobParametersBuilder, "okta-job", oktaUpdateIdpJob);
        else
            return launchJob(jobParametersBuilder, "entra-job", entraJob);
    }

    private JobExecutionResult launchJob(JobParametersBuilder jobParametersBuilder, String jobName, Job job) {
        final var jobParameters = jobParametersBuilder
                .addLong("time", System.currentTimeMillis())
                .toJobParameters();
        try {
            log.info("Starting job {} with parameters: {}", jobName, jobParameters);

            final var jobExecution = jobLauncher.run(job, jobParameters);
            JobSynchronizationManager.register(jobExecution);
            return new JobExecutionResult(jobExecution);
        } catch (Exception e) {
            final var message = "Job %s executed successfully with parameters: %s".formatted(jobName, jobParameters);
            log.error(message, e);
            return new JobExecutionResult(e);
        }
    }
}
