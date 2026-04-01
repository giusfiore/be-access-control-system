package com.msccruises.host.app.acs.services.job;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.batch.core.JobExecution;

@Getter
@AllArgsConstructor
public class JobExecutionResult {
    private final boolean success;
    private final JobExecution jobExecution;
    private final Throwable throwable;

    public JobExecutionResult(JobExecution jobExecution) {
        this.success = true;
        this.jobExecution = jobExecution;
        this.throwable = null;
    }

    public JobExecutionResult(Throwable throwable) {
        this.success = false;
        this.jobExecution = null;
        this.throwable = throwable;
    }
}
