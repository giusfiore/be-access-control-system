package com.msccruises.host.app.acs.job.processor;

import com.msccruises.host.app.acs.entities.user.ProviderMapping;
import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.job.processor.info.MonitoringAggregation;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Set;

import static com.msccruises.host.app.acs.entities.user.ProvidersKey.CONTEMPORARY_ENTRA;
import static com.msccruises.host.app.acs.entities.user.ProvidersKey.EXPLORA_OKTA;
import static java.lang.Boolean.TRUE;

@Component
public class MonitoringAggregationProcessor implements ItemProcessor<User, MonitoringAggregation> {
    @Override
    public MonitoringAggregation process(User item) {
        final var entraProvider = extract(CONTEMPORARY_ENTRA, item.getProviderMapping());
        final var oktaProvider = extract(EXPLORA_OKTA, item.getProviderMapping());

        return entraProvider == null && oktaProvider == null
                ? null
                : new MonitoringAggregation(item, entraProvider, oktaProvider);
    }


    private static int compare(ProviderMapping one, ProviderMapping other) {
        final var oneLastPasswordChange = one.getLastPasswordChange();
        final var otherLastPasswordChange = other.getLastPasswordChange();

        if (oneLastPasswordChange == null && otherLastPasswordChange == null)
            return compare(one.getEnabled(), other.getEnabled());
        if (oneLastPasswordChange == null)
            return 1;
        if (otherLastPasswordChange == null)
            return -1;
        return oneLastPasswordChange.compareTo(otherLastPasswordChange) * -1;
    }

    private static int compare(Boolean one, Boolean other) {
        if (Objects.equals(one, other))
            return 0;
        if (Boolean.TRUE.equals(one))
            return -1;
        if (Boolean.TRUE.equals(other))
            return 1;
        if (Boolean.FALSE.equals(one))
            return 1;
        return -1;
    }

    private ProviderMapping extract(ProvidersKey providersKey, Set<ProviderMapping> providerMappings) {
        final var results = providerMappings
                .stream()
                .filter(provider -> providersKey.equals(provider.getProviderKey()))
                .filter(provider -> !TRUE.equals(provider.getDeprecated()))
                .toList();

        if (results.isEmpty())
            return null;

        if (results.size() == 1)
            return results.get(0);

        final var result = results.stream()
                .sorted(MonitoringAggregationProcessor::compare)
                .toList()
                .get(0);

        results.stream()
                .filter(provider -> !result.getExternalId().equals(provider.getExternalId()))
                .forEach(provider -> provider.setDeprecated(TRUE));

        return result;
    }
}
