package com.msccruises.host.app.acs.services.links;

import com.azure.core.http.HttpMethod;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.services.users.dto.user.nested.LinksDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class DefaultLinkComposer implements LinkComposer {
    private final String domain;
    private final List<DelegatedLinkComposer> delegatedLinkComposers;

    public DefaultLinkComposer(@Value("${domain}") String domain,
                               List<DelegatedLinkComposer> delegatedLinkComposers) {
        this.domain = domain;
        this.delegatedLinkComposers = delegatedLinkComposers;
    }

    @Override
    public List<LinksDto> compose(User user) {
        if (user == null)
            return Collections.emptyList();

        final var links = new ArrayList<LinksDto>();

        computeActivationLink(user).ifPresent(links::add);

        final var optionalLinks = delegatedLinkComposers
                .stream()
                .filter(composer -> composer.supports(user))
                .flatMap(composer -> composer.compose(user).stream())
                .toList();

        links.addAll(optionalLinks);

        return links;
    }

    private Optional<LinksDto> computeActivationLink(User user) {
        if (Boolean.TRUE.equals(user.getIsActive()))
            return Optional.of(new LinksDto(
                    "disable",
                    "Disable",
                    HttpMethod.PATCH,
                    computeUsersLinks(user.getId(), "/deactivate")));
        else
            return Optional.of(new LinksDto(
                    "enable",
                    "Enable",
                    HttpMethod.PATCH,
                    computeUsersLinks(user.getId(), "/activate")));
    }

    private String computeUsersLinks(
            @NonNull UUID userId,
            @NonNull String other) {
        return domain + "/users/" + userId + other;
    }
}
