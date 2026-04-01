package com.msccruises.host.app.acs.config.scheduler.idp;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.job.processor.MonitoringAggregationProcessor;
import com.msccruises.host.app.acs.job.processor.info.MonitoringAggregation;
import com.msccruises.host.app.acs.job.reader.entra.EntraRestItemReader;
import com.msccruises.host.app.acs.job.reader.monitoring.MonitoringItemReader;
import com.msccruises.host.app.acs.job.reader.okta.OktaRestItemReader;
import com.msccruises.host.app.acs.job.writer.MonitoringItemWriter;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.FlowBuilder;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.flow.Flow;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
@EnableBatchProcessing()
public class ScheduledIntegrationJobConfig {
    @Bean
    public Step oktaProcessingStep(OktaRestItemReader memberItemReader,
                                   ProcessingStepConfigurer processingStepConfigurer) {
        return processingStepConfigurer
                .with("oktaProcessingStep", memberItemReader);
    }

    @Bean
    public Step entraProcessingStep(EntraRestItemReader memberItemReader,
                                    ProcessingStepConfigurer processingStepConfigurer) {
        return processingStepConfigurer
                .with("entraProcessingStep", memberItemReader);
    }


    @Bean
    public Step dashboardMonitoringStep(JobRepository jobRepository,
                                        PlatformTransactionManager transactionManager,
                                        MonitoringItemReader monitoringItemReader,
                                        MonitoringAggregationProcessor monitoringAggregationProcessor,
                                        MonitoringItemWriter monitoringItemWriter) {
        return new StepBuilder("dashboardMonitoringStep", jobRepository)
                .<User, MonitoringAggregation>chunk(30, transactionManager)
                .reader(monitoringItemReader)
                .processor(monitoringAggregationProcessor)
                .writer(monitoringItemWriter)
                .build();
    }

    @Profile("prod")
    @Bean(name = "integrationJob")
    public Job integrationJob(JobRepository jobRepository,
                              @Qualifier("oktaProcessingStep") Step oktaPositiveProcessingStep,
                              @Qualifier("entraProcessingStep") Step entraPositiveProcessingStep,
                              @Qualifier("dashboardMonitoringStep") Step dashboardMonitoringStep,
                              OktaRestItemReader oktaMemberItemReader,
                              EntraRestItemReader entraMemberItemReader) {

        final var entraFlow = new FlowBuilder<Flow>("entraFlow")
                .start(entraPositiveProcessingStep)
                .build();

        final var oktaFlow = new FlowBuilder<Flow>("oktaFlow")
                .start(oktaPositiveProcessingStep)
                .build();

        final var parallelFlower = new FlowBuilder<Flow>("parallelFlow")
                .split(new SimpleAsyncTaskExecutor())
                .add(entraFlow, oktaFlow)
                .build();

        return new JobBuilder("integrationJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .listener(oktaMemberItemReader)
                .listener(entraMemberItemReader)
                .start(parallelFlower)
                .next(dashboardMonitoringStep)
                .end()
                .build();
    }

    @Profile("!prod")
    @Bean(name = "integrationJob")
    public Job nonProdIntegrationJob(JobRepository jobRepository,
                                     @Qualifier("entraProcessingStep") Step entraPositiveProcessingStep,
                                     @Qualifier("dashboardMonitoringStep") Step dashboardMonitoringStep,
                                     OktaRestItemReader oktaMemberItemReader,
                                     EntraRestItemReader entraMemberItemReader) {

        final var entraFlow = new FlowBuilder<Flow>("entraFlow")
                .start(entraPositiveProcessingStep)
                .build();

        final var parallelFlower = new FlowBuilder<Flow>("parallelFlow")
                .split(new SimpleAsyncTaskExecutor())
                .add(entraFlow)
                .build();

        return new JobBuilder("integrationJob", jobRepository)
                .incrementer(new RunIdIncrementer())
                .listener(oktaMemberItemReader)
                .listener(entraMemberItemReader)
                .start(parallelFlower)
                .next(dashboardMonitoringStep)
                .end()
                .build();
    }
}
