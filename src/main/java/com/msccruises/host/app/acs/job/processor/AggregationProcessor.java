package com.msccruises.host.app.acs.job.processor;

import com.msccruises.host.app.acs.config.client.pelago.crew.CrewProxy;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.job.adapter.Member;
import com.msccruises.host.app.acs.job.processor.info.AggregatedData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;
import org.springframework.batch.item.ExecutionContext;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
public class AggregationProcessor implements ItemProcessor<Member, AggregatedData>, StepExecutionListener {

    private ExecutionContext executionContext;

    @Override
    public void beforeStep(StepExecution stepExecution) {
        this.executionContext = stepExecution.getExecutionContext();
    }

    private final UserRepository userRepository;
    private final CrewProxy crewProxy;

    public AggregationProcessor(UserRepository userRepository, CrewProxy crewProxy) {
        this.userRepository = userRepository;
        this.crewProxy = crewProxy;
    }


    @Override
    public AggregatedData process(Member member) {
        final var employeeId = member.getEmployeeId();

        // if the employeeId is null or -1, return null
        if (employeeId == null || employeeId == -1) {
            return null;
        }

        final var user = userRepository.providerMappingByEmployeeId(employeeId);

        if (user.isEmpty()) {
            selfHeal(employeeId, member.getBusinessUnitUUID());
            executionContext.put(employeeId.toString(), false);
            return null;
        } else {
            executionContext.put(employeeId.toString(), true);
        }

        return user
                .map(value -> new AggregatedData(member, value))
                .orElse(null);
    }

    private void selfHeal(Integer employeeId, UUID businessUnitUUID) {
        try {
            crewProxy.requestUserPropagation(employeeId, businessUnitUUID);
        } catch (Exception e) {
            log.error("Error while self healing employeeId: {}", employeeId, e);
        }
    }
}
