package com.msccruises.host.app.acs.job.reader.entra;

import com.msccruises.host.app.acs.config.client.entra.EntraProxy;
import com.msccruises.host.app.acs.config.client.entra.dto.EntraMemberDto;
import com.msccruises.host.app.acs.job.adapter.Member;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.batch.item.ItemReader;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Component
public class EntraRestItemReader implements ItemReader<Member>, JobExecutionListener {
    private final EntraProxy entraProxy;
    private final List<EntraMemberDto> currentBuffer = new ArrayList<>();
    private URI uri = initUri();

    private static URI initUri() {
        return UriComponentsBuilder
                .fromHttpUrl("https://graph.microsoft.com/v1.0/groups")
                .pathSegment("2f4242fc-c3d8-48cb-a1c9-ee8a409b0c87")
                .pathSegment("members")
                .queryParam("$top", 30)
                .queryParam("$select", "givenName,surname,userPrincipalName,id,officeLocation,jobTitle,employeeId,accountEnabled,lastPasswordChangeDateTime")
                .build()
                .toUri();
    }

    @Override
    public void beforeJob(@NonNull JobExecution jobExecution) {
        JobExecutionListener.super.beforeJob(jobExecution);
        this.uri = initUri();
        currentBuffer.clear();
    }

    @Override
    public void afterJob(@NonNull JobExecution jobExecution) {
        this.uri = initUri();
        currentBuffer.clear();
        JobExecutionListener.super.afterJob(jobExecution);

    }

    public EntraRestItemReader(EntraProxy entraProxy) {
        this.entraProxy = entraProxy;
    }

    @Override
    public Member read() {
        if (!currentBuffer.isEmpty())
            return currentBuffer.remove(0);

        // Se non c'è più una URI (fine delle pagine), termina la lettura
        if (uri == null)
            return null;


        // Effettua la chiamata REST per ottenere la pagina corrente
        final var members = entraProxy.getMembers(uri);
        uri = members.getNext();

        // Se non ci sono risultati, termina la lettura
        final var result = members.getResult();
        if (result == null || result.isEmpty())
            return null;

        // Aggiungi i risultati al buffer e restituisci il primo elemento
        currentBuffer.addAll(result);
        return currentBuffer.remove(0);
    }
}
