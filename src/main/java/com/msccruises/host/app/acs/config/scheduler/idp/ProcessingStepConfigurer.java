package com.msccruises.host.app.acs.config.scheduler.idp;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.job.adapter.Member;
import com.msccruises.host.app.acs.job.processor.AggregationProcessor;
import com.msccruises.host.app.acs.job.processor.ChangesApplierProcessor;
import com.msccruises.host.app.acs.job.writer.MongoItemWriter;
import lombok.AllArgsConstructor;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.support.CompositeItemProcessor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;

@Component
@AllArgsConstructor
public class ProcessingStepConfigurer {
    private final JobRepository jobRepository;
    private final PlatformTransactionManager transactionManager;
    private final AggregationProcessor aggregationProcessor;
    private final ChangesApplierProcessor changesApplierProcessor;
    private final MongoItemWriter mongoItemWriter;

    public Step with(
            String stepName,
            ItemReader<Member> memberItemReader,
            int chunkSize) {
        final var compositeProcessor = new CompositeItemProcessor<Member, User>(
                aggregationProcessor,
                changesApplierProcessor);

        return new StepBuilder(stepName, jobRepository)
                .<Member, User>chunk(chunkSize, transactionManager)
                .reader(memberItemReader)
                .processor(compositeProcessor)
                .writer(mongoItemWriter)
                .listener(aggregationProcessor)
                .build();
    }

    public Step with(
            String stepName,
            ItemReader<Member> memberItemReader) {
        return with(stepName, memberItemReader, 30);
    }
}
