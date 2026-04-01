package com.msccruises.host.app.acs.job.reader.entra;

import com.msccruises.host.app.acs.config.client.entra.EntraProxy;
import com.msccruises.host.app.acs.config.client.entra.dto.EntraMemberDto;
import com.msccruises.host.app.acs.config.client.entra.dto.PagedEntraResponse;
import com.msccruises.host.app.acs.job.adapter.Member;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.item.ItemReader;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

import static com.msccruises.host.app.acs.job.util.JobParameterExtractor.getRequiredIntParameter;

@Component
public class EntraSingleMemberRestItemReader implements ItemReader<Member>, JobExecutionListener {
    private final EntraProxy entraProxy;
    private String employeeId;
    private boolean found = false;

    public EntraSingleMemberRestItemReader(EntraProxy entraProxy) {
        this.entraProxy = entraProxy;
    }

    private static boolean checkPresence(PagedEntraResponse<EntraMemberDto> user) {
        return user == null ||
               user.getResult() == null ||
               user.getResult().isEmpty();
    }

    @Override
    public void beforeJob(@NonNull JobExecution jobExecution) {
        JobExecutionListener.super.beforeJob(jobExecution);
        employeeId = getRequiredIntParameter(jobExecution, "employeeId") + "";
        found = false;
    }

    @Override
    public Member read() {
        if (found) {
            return null;
        }

        final var userUri = buildUserUri(employeeId);
        final var user = fetchMembers(userUri);

        if (checkPresence(user)) return null;

        final var groupUri = buildGroupUri(user.getResult().get(0).getId());
        final var member = fetchMembers(groupUri);

        if (checkPresence(member)) return null;

        found = true;
        return member.getResult().get(0);
    }

    @Override
    public void afterJob(@NonNull JobExecution jobExecution) {
        employeeId = null;
        found = false;
        JobExecutionListener.super.afterJob(jobExecution);
    }

    private URI buildUserUri(String employeeId) {
        return UriComponentsBuilder
                .fromHttpUrl("https://graph.microsoft.com/v1.0/users")
                .queryParam("$filter", "employeeId eq '" + employeeId + "'")
                .build()
                .toUri();
    }

    private URI buildGroupUri(String memberId) {
        return UriComponentsBuilder
                .fromHttpUrl("https://graph.microsoft.com/v1.0/groups")
                .pathSegment("2f4242fc-c3d8-48cb-a1c9-ee8a409b0c87")
                .pathSegment("members")
                .queryParam("$select", "givenName,surname,userPrincipalName,id,officeLocation,jobTitle,employeeId,accountEnabled,lastPasswordChangeDateTime")
                .queryParam("$filter", "id eq '" + memberId + "'")
                .build()
                .toUri();
    }

    private PagedEntraResponse<EntraMemberDto> fetchMembers(URI uri) {
        return entraProxy.getMembers(uri);
    }
}
