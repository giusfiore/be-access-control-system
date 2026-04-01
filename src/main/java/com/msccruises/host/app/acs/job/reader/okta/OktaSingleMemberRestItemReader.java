package com.msccruises.host.app.acs.job.reader.okta;

import com.msccruises.host.app.acs.job.adapter.Member;
import com.msccruises.host.app.acs.job.adapter.impl.OktaUserAdapter;
import com.msccruises.host.app.okta.client.properties.OktaGroup;
import com.msccruises.host.app.okta.client.proxy.OktaProxy;
import com.msccruises.host.app.okta.client.proxy.okta.OktaUserResponseDto;
import com.msccruises.host.app.okta.client.services.resolver.OktaGroupResolver;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.item.ItemReader;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.List;

import static com.msccruises.host.app.acs.job.util.JobParameterExtractor.getRequiredIntParameter;

@Component
public class OktaSingleMemberRestItemReader implements ItemReader<Member>, JobExecutionListener {
    private final OktaProxy oktaProxy;
    private final String groupId;
    private String employeeId = null;
    private boolean employeeReturned = false;

    public OktaSingleMemberRestItemReader(OktaProxy oktaProxy, OktaGroupResolver oktaGroupResolver) {
        this.oktaProxy = oktaProxy;
        this.groupId = oktaGroupResolver.getGroupId(OktaGroup.HOST_APP);
    }

    @Override
    public void beforeJob(@NonNull JobExecution jobExecution) {
        JobExecutionListener.super.beforeJob(jobExecution);
        this.employeeId = getRequiredIntParameter(jobExecution, "employeeId") + "";
        this.employeeReturned = false;
    }

    @Override
    public void afterJob(@NonNull JobExecution jobExecution) {
        this.employeeId = null;
        this.employeeReturned = false;
        JobExecutionListener.super.afterJob(jobExecution);
    }

    @Override
    public Member read() {
        if (employeeReturned) {
            return null;
        }

        List<OktaUserResponseDto> response = oktaProxy.getUsersByGroup(groupId);

        if (response != null && !response.isEmpty()) {
            OktaUserAdapter result = response.stream()
                    .filter(user -> user.getProfile() != null)
                    .filter(user -> user.getProfile().getEmployeeId().equals(employeeId))
                    .findFirst()
                    .map(OktaUserAdapter::new)
                    .orElse(null);

            employeeReturned = result != null;
            return result;
        }
        return null;
    }
}
