package com.msccruises.host.app.acs.services.job;

import com.msccruises.host.app.acs.job.adapter.Member;
import org.springframework.lang.NonNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface JobTriggerService {
    CompletableFuture<JobExecutionResult> triggerIdpJob();

    JobExecutionResult triggerIdpJob(@NonNull UUID uiBusinessUnit, @NonNull Integer employeeId);

    JobExecutionResult triggerIdpJob(@NonNull UUID uiBusinessUnit, @NonNull Member simpleMember);
}
