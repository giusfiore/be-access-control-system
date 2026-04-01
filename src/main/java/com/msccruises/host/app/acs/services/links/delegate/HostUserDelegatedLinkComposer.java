package com.msccruises.host.app.acs.services.links.delegate;

import com.azure.core.http.HttpMethod;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.services.links.DelegatedLinkComposer;
import com.msccruises.host.app.acs.services.users.dto.user.nested.LinksDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class HostUserDelegatedLinkComposer implements DelegatedLinkComposer {
    private final String domain;

    public HostUserDelegatedLinkComposer(@Value("${domain}") String domain) {
        this.domain = domain;
    }

    @Override
    public boolean supports(User user) {
        return user != null
               && user.getHostUserInfo() != null
               && user.getHostUserInfo().getEmployeeId() != null;
    }

    @Override
    public List<LinksDto> compose(User user) {
        final var links = new ArrayList<LinksDto>();

        computeIpdCreationLink(user).ifPresent(links::add);
        computeUnmockLink(user).ifPresent(links::add);

        return links;
    }

    private Optional<LinksDto> computeUnmockLink(User user) {
        if (user.getMockingInfo() == null)
            return Optional.empty();

        return Optional.of(new LinksDto(
                "unmock",
                "Unmock",
                HttpMethod.DELETE,
                domain + "/users/" + user.getId() + "/mock"));
    }

    private Optional<LinksDto> computeIpdCreationLink(User user) {
        return Optional.of(new LinksDto(
                "sync",
                "Sync",
                HttpMethod.PATCH,
                computeUsersLinks(user.getId())));
    }

    private String computeUsersLinks(
            @NonNull UUID userId) {
        return domain + "/users/" + userId + "/sync";
    }
}
