package com.msccruises.host.app.acs.services.links.delegate;

import com.azure.core.http.HttpMethod;
import com.msccruises.host.app.acs.entities.user.ProviderMapping;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.services.links.DelegatedLinkComposer;
import com.msccruises.host.app.acs.services.users.dto.user.nested.LinksDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import static com.msccruises.host.app.acs.Constant.EXPLORA_UI;

@Component
public class ExploraDelegatedLinkComposer implements DelegatedLinkComposer {
    private final String domain;

    public ExploraDelegatedLinkComposer(@Value("${domain}") String domain) {
        this.domain = domain;
    }

    private static boolean hasExploraHostAccount(Set<ProviderMapping> providerMapping) {
        if (providerMapping == null)
            return true;

        return providerMapping
                .stream()
                .map(ProviderMapping::getSubject)
                .filter(Objects::nonNull)
                .anyMatch(sub -> sub.contains("@explorahosts.com"));
    }

    @Override
    public boolean supports(User user) {
        return EXPLORA_UI.equals(user.getUiBusinessUnit());
    }

    @Override
    public List<LinksDto> compose(User user) {
        return computeIpdCreationLink(user)
                .map(List::of)
                .orElseGet(List::of);
    }

    private Optional<LinksDto> computeIpdCreationLink(User user) {
        final var hostUserInfo = user.getHostUserInfo();
        if (hostUserInfo == null)
            return Optional.empty();

        final var employeeId = hostUserInfo.getEmployeeId();
        if (employeeId == null)
            return Optional.empty();

        final var providerMapping = user.getProviderMapping();
        if (hasExploraHostAccount(providerMapping))
            return Optional.of(new LinksDto(
                    "delete",
                    "Delete idp account",
                    HttpMethod.DELETE,
                    getEndpoint(employeeId)));

        final var dateOfBirth = user.getDateOfBirth();
        if (dateOfBirth == null)
            return Optional.empty();

        return Optional.of(
                new LinksDto(
                        "create",
                        "Create idp account",
                        HttpMethod.POST,
                        getEndpoint(employeeId)));
    }

    private String getEndpoint(Integer employeeId) {
        return "%s/accounts/crew/%d".formatted(domain, employeeId);
    }
}
