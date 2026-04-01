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

import java.util.ArrayList;
import java.util.List;

@Component
public class OktaRestItemReader implements ItemReader<Member>, JobExecutionListener {
    private final String groupId;
    private final OktaProxy oktaProxy;
    private final List<OktaUserAdapter> currentBuffer = new ArrayList<>();
    private boolean callMade;

    public OktaRestItemReader(OktaProxy oktaProxy, OktaGroupResolver oktaGroupResolver) {
        this.oktaProxy = oktaProxy;
        this.groupId = oktaGroupResolver.getGroupId(OktaGroup.HOST_APP);
    }

    @Override
    public void beforeJob(@NonNull JobExecution jobExecution) {
        JobExecutionListener.super.beforeJob(jobExecution);
        this.currentBuffer.clear();
        callMade = false;
    }

    @Override
    public void afterJob(@NonNull JobExecution jobExecution) {
        this.currentBuffer.clear();
        this.callMade = false;
        JobExecutionListener.super.afterJob(jobExecution);
    }

    @Override
    public Member read() {
        if (!currentBuffer.isEmpty()) {
            return currentBuffer.remove(0);
        }

        if (!callMade) {
            List<OktaUserResponseDto> response = oktaProxy.getUsersByGroup(groupId);
            callMade = true;

            if (response != null && !response.isEmpty()) {
                response.forEach(userResponse -> currentBuffer.add(new OktaUserAdapter(userResponse)));
            }
        }

        return currentBuffer.isEmpty() ? null : currentBuffer.remove(0);
    }
}
