package com.msccruises.host.app.acs.config.scheduler;

import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.quartz.*;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.text.ParseException;
import java.util.TimeZone;

@Slf4j
@Configuration
public class QuartzConfig {

    @Bean
    @ConditionalOnProperty(name = "host-app.jobs.integration", havingValue = "true")
    public JobDetail integrationJobDetail() {
        return JobBuilder
                .newJob(EntraIntegrationQuartzJob.class)
                .withIdentity("integrationJob")
                .storeDurably()
                .build();
    }

    @Bean
    @Profile("!local")
    @ConditionalOnProperty(name = "host-app.jobs.integration", havingValue = "true")
    public Trigger entraIntegrationJobTrigger(
            @Qualifier("integrationJobDetail") JobDetail entraIntegrationJobDetail) throws ParseException {
        final var cronExpression = new CronExpression("0 0 23 * * ?");
        cronExpression.setTimeZone(TimeZone.getTimeZone("Z"));
        return TriggerBuilder
                .newTrigger()
                .forJob(entraIntegrationJobDetail)
                .withIdentity("integrationCronTrigger")
                .withSchedule(CronScheduleBuilder.cronSchedule(cronExpression))
                .build();
    }

    @Bean
    @Profile("local")
    @ConditionalOnProperty(name = "host-app.jobs.integration", havingValue = "true")
    public Trigger integrationJobTriggerLocal(
            @Qualifier("integrationJobDetail") JobDetail entraIntegrationJobDetail) {
        return TriggerBuilder
                .newTrigger()
                .forJob(entraIntegrationJobDetail)
                .withIdentity("integrationCronTrigger")
                .startNow()
                .build();
    }

    @NoArgsConstructor
    public static class EntraIntegrationQuartzJob implements Job {
        @Autowired
        private JobLauncher jobLauncher;

        @Autowired
        @Qualifier("integrationJob")
        private org.springframework.batch.core.Job job;

        @Override
        public void execute(JobExecutionContext context) throws JobExecutionException {
            try {
                JobParameters jobParameters = new JobParametersBuilder()
                        .addLong("time", System.currentTimeMillis()) // Ensure unique parameters
                        .toJobParameters();
                log.info("Starting job entra integration");
                jobLauncher.run(job, jobParameters);
            } catch (Exception e) {
                throw new JobExecutionException(e);
            }
        }
    }
}
