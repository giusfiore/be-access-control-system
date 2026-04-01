package com.msccruises.host.app.acs.config.scheduler.idp;

import com.msccruises.host.app.acs.job.reader.entra.EntraSingleMemberRestItemReader;
import com.msccruises.host.app.acs.job.reader.okta.OktaSingleMemberAllParamsItemReader;
import com.msccruises.host.app.acs.job.reader.okta.OktaSingleMemberRestItemReader;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.FlowBuilder;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.flow.Flow;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.SimpleAsyncTaskExecutor;

@Configuration
public class TriggeredBatchJobConfig {
    private static Job getJob(String triggeredFlow,
                              Step positiveProcessingStep,
                              String triggeredIntegrationJob,
                              JobRepository jobRepository,
                              Step dashboardMonitoringStep,
                              JobExecutionListener jobExecutionListener) {
        final var flow = new FlowBuilder<Flow>(triggeredFlow)
                .start(positiveProcessingStep)
                .build();

        final var parallelFlower = new FlowBuilder<Flow>("parallelTriggeredFlow")
                .split(new SimpleAsyncTaskExecutor())
                .add(flow)
                .build();

        return new JobBuilder(triggeredIntegrationJob, jobRepository)
                .incrementer(new RunIdIncrementer())
                .listener(jobExecutionListener)
                .start(parallelFlower)
                .next(dashboardMonitoringStep)
                .end()
                .build();
    }

    @Bean
    public Step entraSingleMemberIntrationStep(EntraSingleMemberRestItemReader memberItemReader,
                                               ProcessingStepConfigurer processingStepConfigurer) {
        return processingStepConfigurer
                .with("entraTriggeredProcessingStep", memberItemReader);
    }

    @Bean
    public Job entraSingleMemberIntegrationJob(JobRepository jobRepository,
                                               @Qualifier("entraSingleMemberIntrationStep") Step entraPositiveProcessingStep,
                                               @Qualifier("dashboardMonitoringStep") Step dashboardMonitoringStep,
                                               EntraSingleMemberRestItemReader memberItemReader) {

        return getJob("entraTriggeredFlow",
                entraPositiveProcessingStep,
                "entraTriggeredIntegrationJob",
                jobRepository,
                dashboardMonitoringStep,
                memberItemReader);
    }

    @Bean
    public Step oktaSingleMemberProcessingStep(OktaSingleMemberRestItemReader memberItemReader,
                                               ProcessingStepConfigurer processingStepConfigurer) {
        return processingStepConfigurer
                .with("oktaTriggeredProcessingStep", memberItemReader);
    }

    @Bean
    public Job oktaSingleMemberIntegrationJob(JobRepository jobRepository,
                                              @Qualifier("oktaSingleMemberProcessingStep") Step oktaPositiveProcessingStep,
                                              @Qualifier("dashboardMonitoringStep") Step dashboardMonitoringStep,
                                              OktaSingleMemberRestItemReader memberItemReader) {

        return getJob("oktaTriggeredFlow",
                oktaPositiveProcessingStep,
                "oktaTriggeredIntegrationJob",
                jobRepository,
                dashboardMonitoringStep,
                memberItemReader);
    }

    @Bean
    public Step oktaUpdateIdpTriggeredProcessingStep(
            OktaSingleMemberAllParamsItemReader oktaSingleMemberAllParamsItemReader,
            ProcessingStepConfigurer processingStepConfigurer) {
        return processingStepConfigurer
                .with("oktaUpdateIdpTriggeredProcessingStep", oktaSingleMemberAllParamsItemReader);
    }


    @Bean
    public Job oktaUpdateIdpTriggeredIntegrationJob(JobRepository jobRepository,
                                                    @Qualifier("oktaUpdateIdpTriggeredProcessingStep") Step oktaPositiveProcessingStep,
                                                    @Qualifier("dashboardMonitoringStep") Step dashboardMonitoringStep,
                                                    OktaSingleMemberAllParamsItemReader oktaSingleMemberAllParamsItemReader) {

        return getJob("oktaUpdateIdpTriggeredFlow",
                oktaPositiveProcessingStep,
                "oktaUpdateIdpTriggeredIntegrationJob",
                jobRepository,
                dashboardMonitoringStep,
                oktaSingleMemberAllParamsItemReader);
    }
}
