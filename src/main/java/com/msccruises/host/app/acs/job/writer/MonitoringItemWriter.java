package com.msccruises.host.app.acs.job.writer;

import com.msccruises.host.app.acs.config.mongo.UuidIdentifiedEntity;
import com.msccruises.host.app.acs.entities.user.ProviderMapping;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.job.processor.info.MonitoringAggregation;
import com.msccruises.host.app.acs.services.monitoring.AcsMonitoringService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@AllArgsConstructor
public class MonitoringItemWriter implements ItemWriter<MonitoringAggregation> {

    private final AcsMonitoringService acsMonitoringService;
    private final UserRepository userRepository;

    @Override
    public void write(Chunk<? extends MonitoringAggregation> chunk) {

        chunk.forEach(this::monitor);
        debug(chunk);
    }

    private void monitor(MonitoringAggregation item){
        final var user = item.user();
        final var contemporaryProvider = item.contemporary();
        final var exploraProvider = item.explora();

        if(contemporaryProvider != null)
            monitor(user, contemporaryProvider);

        if(exploraProvider != null)
            monitor(user, exploraProvider);
        
        // Fix providerMapping is null
        Set<ProviderMapping> safeSet = user.getProviderMapping() == null
        	    ? Set.of()
        	    : user.getProviderMapping().stream()
        	        .filter(Objects::nonNull)
        	        .collect(Collectors.toSet());

        userRepository.updateProviderMapping(user.getId(), safeSet);
    }

    private void monitor(User user, ProviderMapping providerMapping){

        final var reference = Boolean.TRUE.equals(providerMapping.getEnabled())
                ? providerMapping.getSubject()
                : null;

        try {
            Thread.sleep(500);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Monitoring sleep interrupted", e);
        }

        acsMonitoringService.monitorAccount(
                providerMapping.getUiBusinessUnit(),
                user,
                reference);

        providerMapping.setLastEntityPropagation(providerMapping.getLastEntityChange());
    }

    private void debug(Chunk<? extends MonitoringAggregation> chunk) {
        final var uis = chunk
                .getItems()
                .stream()
                .map(MonitoringAggregation::user)
                .map(UuidIdentifiedEntity::getId)
                .toList();
        log.info("Monitoring terminated for user ids: {}", uis);
    }
}
