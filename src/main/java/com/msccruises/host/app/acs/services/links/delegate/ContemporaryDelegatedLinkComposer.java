package com.msccruises.host.app.acs.services.links.delegate;

import com.azure.core.http.HttpMethod;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.services.links.DelegatedLinkComposer;
import com.msccruises.host.app.acs.services.users.dto.user.nested.LinksDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

import static com.msccruises.host.app.acs.Constant.CONTEMPORARY_UI;

@Component
public class ContemporaryDelegatedLinkComposer implements DelegatedLinkComposer {
    private final String domain;

    public ContemporaryDelegatedLinkComposer(@Value("${domain}") String domain) {
        this.domain = domain;
    }

    @Override
    public boolean supports(User user) {
        return CONTEMPORARY_UI.equals(user.getUiBusinessUnit());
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

        final var dateOfBirth = user.getDateOfBirth();
        if (dateOfBirth == null)
            return Optional.empty();

        return Optional.of(
                new LinksDto(
                        "reset",
                        "Reset account password",
                        HttpMethod.POST,
                        getEndpoint(employeeId)));
    }

    private String getEndpoint(Integer employeeId) {
        return "%s/accounts/crew/%d".formatted(domain, employeeId);
    }
}
