package com.msccruises.host.app.acs.job.reader.okta;

import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import com.msccruises.host.app.acs.job.adapter.Member;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.item.ItemReader;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

import static com.msccruises.host.app.acs.job.util.JobParameterExtractor.*;

@Component
public class OktaSingleMemberAllParamsItemReader implements ItemReader<Member>, JobExecutionListener {
    private SimpleMember member;
    private boolean employeeReturned = false;

    @Override
    public void beforeJob(@NonNull JobExecution jobExecution) {
        JobExecutionListener.super.beforeJob(jobExecution);
        this.employeeReturned = false;

        var lastPasswordChange = getRequiredLocalDateTimeParameter(jobExecution, "lastPasswordChangeDateTime");
        final var lastPasswordChangeInstant = LocalDateTime.MIN.equals(lastPasswordChange)
                ? null
                : lastPasswordChange.atOffset(ZoneOffset.UTC).toInstant();

        this.member = new SimpleMember(
                getRequiredStringParameter(jobExecution, "id"),
                getRequiredStringParameter(jobExecution, "userPrincipalName"),
                getRequiredIntParameter(jobExecution, "employeeId"),
                getRequiredBooleanParameter(jobExecution, "accountEnabled"),
                lastPasswordChangeInstant,
                getRequiredUUIDParameter(jobExecution, "businessUnitUUID"),
                ProvidersKey.from(getRequiredStringParameter(jobExecution, "providersKey")));
    }

    @Override
    public void afterJob(@NonNull JobExecution jobExecution) {
        this.member = null;
        this.employeeReturned = false;
        JobExecutionListener.super.afterJob(jobExecution);
    }

    @Override
    public Member read() {
        if (employeeReturned) {
            return null;
        }

        employeeReturned = true;

        return member;
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SimpleMember implements Member {
        private String id;
        private String userPrincipalName;
        private Integer employeeId;
        private Boolean accountEnabled;
        private Instant lastPasswordChangeDateTime;
        private UUID businessUnitUUID;
        private ProvidersKey providersKey;
    }
}
