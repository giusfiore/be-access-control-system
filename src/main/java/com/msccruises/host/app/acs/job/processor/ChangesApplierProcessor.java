package com.msccruises.host.app.acs.job.processor;

import com.msccruises.host.app.acs.entities.user.ProviderMapping;
import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.job.adapter.Member;
import com.msccruises.host.app.acs.job.processor.info.AggregatedData;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.io.Serial;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

@Component
public class ChangesApplierProcessor implements ItemProcessor<AggregatedData, User> {
    private final Instant changesApplierStartTime;

    public ChangesApplierProcessor() {
        this.changesApplierStartTime = Instant.now();
    }

    @Override
    public User process(@NonNull AggregatedData aggregate) {

        final var member = aggregate.member();

        final var user = aggregate.user();

        final var providerMappingOpt = user
                .getProviderMapping()
                .stream()
                .filter(provider -> member.getProvidersKey().equals(provider.getProviderKey()))
                .filter(provider -> Objects.equals(member.getId(), provider.getExternalId()))
                .findFirst();

        try {
            providerMappingOpt.ifPresentOrElse(
                    provider -> merge(provider, member),
                    () -> create(member, user));
        } catch (NoChangesDetectedException e) {
            return null;
        }

        return user;
    }

    private void create(Member member, User user) {
        final var provider = new ProviderMapping(
                member.getBusinessUnitUUID(),
                member.getProvidersKey(),
                member.getId(),
                member.getUserPrincipalName(),
                member.getAccountEnabled(),
                changesApplierStartTime,
                member.getLastPasswordChangeDateTime(),
                null,
                null,
                null,
                null);

        user.getProviderMapping().add(provider);
    }

    private void merge(ProviderMapping provider, Member member) {

        final var principalName = member.getUserPrincipalName();
        final var accountEnabled = member.getAccountEnabled();
        final var lastPwdChange = member.getLastPasswordChangeDateTime();
        final var enabled = computeEnabled(member.getProvidersKey(), accountEnabled, lastPwdChange);

        boolean isChanged =
                (lastPwdChange != null && !Objects.equals(provider.getLastPasswordChange(), lastPwdChange))
                || !Objects.equals(provider.getEnabled(), enabled)
                || !Objects.equals(provider.getExternalId(), member.getId())
                || !Objects.equals(provider.getSubject(), principalName);

        if (!isChanged)
            throw new NoChangesDetectedException("No changes detected for user: " + member);

        provider.setLastEntityChange(changesApplierStartTime);
        provider.setSubject(principalName);
        provider.setExternalId(member.getId());
        provider.setEnabled(enabled);
        // Some reader cannot fetch this data for this reason if this data is missing is not overridden
        if (provider.getLastPasswordChange() != null)
            provider.setLastPasswordChange(lastPwdChange);
    }

    private Boolean computeEnabled(ProvidersKey providersKey, Boolean accountEnabled, Instant lastPasswordChange) {
        return switch (providersKey) {
            case EXPLORA_OKTA -> Boolean.TRUE.equals(accountEnabled);
            case CONTEMPORARY_ENTRA -> Boolean.TRUE.equals(accountEnabled)
                                       && lastPasswordChange != null
                                       && lastPasswordChange.isAfter(Instant.now().minusSeconds(Duration.ofDays(6 * 30).getSeconds()));
        };
    }

    private static class NoChangesDetectedException extends RuntimeException {
        @Serial
        private static final long serialVersionUID = -8498109262131392697L;

        public NoChangesDetectedException(String message) {
            super(message);
        }
    }
}
