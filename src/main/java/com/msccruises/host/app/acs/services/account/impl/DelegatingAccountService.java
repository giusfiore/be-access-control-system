package com.msccruises.host.app.acs.services.account.impl;

import com.msccruises.host.app.acs.config.client.pelago.crew.CrewProxy;
import com.msccruises.host.app.acs.config.client.pelago.processor.dto.OktaAccountInfoRto;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.job.reader.okta.OktaSingleMemberAllParamsItemReader.SimpleMember;
import com.msccruises.host.app.acs.services.account.AccountActionRequest;
import com.msccruises.host.app.acs.services.account.AccountActionResponse;
import com.msccruises.host.app.acs.services.account.AccountCreationRequest;
import com.msccruises.host.app.acs.services.account.AccountService;
import com.msccruises.host.app.acs.services.job.JobTriggerService;
import com.msccruises.host.app.acs.services.monitoring.AcsMonitoringService;
import com.msccruises.host.app.commons.error.ServiceException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.SortedSet;
import java.util.UUID;

import static com.msccruises.host.app.acs.Constant.CONTEMPORARY_UI;
import static com.msccruises.host.app.acs.Constant.EXPLORA_UI;

@Slf4j
@Component
@AllArgsConstructor
public class DelegatingAccountService implements AccountService {
    private final UserRepository repository;
    private final CrewProxy crewProxy;
    private final AcsMonitoringService monitoringService;
    private final List<DelegatedAccountService> delegate;
    private final SortedSet<AccountCreationRequestValidator> validators;
    private final JobTriggerService jobTriggerService;

    @Override
    public AccountActionResponse createFromUnauthenticatedUser(AccountCreationRequest request) {
        final var user = getUser(request.getEmployeeId());
        validators.forEach(v -> v.validate(request, user));

        AccountActionResponse response;
        try {
            response = getDelegatedAccountService(user.getUiBusinessUnit())
                    .create(user);
        } catch (Exception e) {
            if (e instanceof ServiceException)
                throw e;

            log.error("Error orchestrating user: {} on the identity manager", request.getEmployeeId(), e);
            throw new ServiceException(
                    String.format("Error orchestrating user: %s on the identity manager", request.getEmployeeId()),
                    HttpStatus.BAD_GATEWAY,
                    e,
                    "Sorry, an error has occurred during the identity and access manager orchestration. (Cg001)");
        }

        if (user.isUnsigned()) {
            user.getSignedUpBusinessUnits()
                    .add(user.getUiBusinessUnit());

            repository.save(user);
        }

        return response;
    }

    @Override
    public AccountActionResponse create(AccountActionRequest request) {
        var user = getUser(request);
        return getDelegatedAccountService(user.getUiBusinessUnit()).create(user);
    }

    @Override
    public AccountActionResponse delete(AccountActionRequest request) {
        var user = getUser(request);
        return getDelegatedAccountService(request.getPrincipalBusinessUnit()).delete(user);
    }

    private DelegatedAccountService getDelegatedAccountService(UUID uiBusinessUnit) {
        return delegate
                .stream()
                .filter(d -> d.supports(uiBusinessUnit))
                .findFirst()
                .orElseThrow(() -> new ServiceException("No service found for the given business unit", HttpStatus.NOT_FOUND));
    }

    @Override
    public void update(OktaAccountInfoRto request) {
        if (request.getOktaId() == null) {
            deleteLocalIdentity(request);
        } else {
            launchJob(request);
        }
    }

    private void launchJob(OktaAccountInfoRto request) {
        try {
            SimpleMember simpleMember = new SimpleMember(
                    request.getOktaId(),
                    request.getOktaLogin(),
                    request.getEmployeeId(),
                    request.getAccountEnabled(),
                    request.getLastPasswordChangeDateTime(),
                    request.getBusinessUnitUUID(),
                    request.getProvidersKey()
            );

            jobTriggerService.triggerIdpJob(EXPLORA_UI, simpleMember);
        } catch (Exception e) {
            throw new ServiceException("Failed to launch job", HttpStatus.INTERNAL_SERVER_ERROR, e);
        }
    }

    private void deleteLocalIdentity(OktaAccountInfoRto request) {
        final var user = getUser(request.getEmployeeId());
        final var providerMappings = user.getProviderMapping();
        final var subject = request.getOktaLogin();
        final var wasRemoved = providerMappings
                .removeIf(pm -> pm.getSubject() != null && pm.getSubject().equalsIgnoreCase(subject));
        if (wasRemoved)
            monitoringService.monitorAccount(EXPLORA_UI, user, null);
    }

    private User getUser(Integer employeeId) {
        return repository
                .findByEmployeeId(employeeId)
                .orElseThrow(() -> requestPropagationAndThrow(employeeId));
    }

    private User getUser(AccountActionRequest request) {
        final var user = getUser(request.getEmployeeId());
        final var userBusinessUnit = user.getHostUserInfo().getUiBusinessUnit();

        if (request.hasGrantOn(userBusinessUnit))
            return user;

        throw new ServiceException(
                "The user belongs to another business unit than the one requested.",
                HttpStatus.FORBIDDEN,
                "The user belongs to another business unit than the one requested. (Cg010)");
    }

    private ServiceException requestPropagationAndThrow(Integer employeeId) {
        crewProxy.requestUserPropagation(employeeId, CONTEMPORARY_UI);
        return new ServiceException(
                "User not found, The user is requested to be self healed.",
                HttpStatus.NOT_FOUND,
                "Sorry, we are trying to retrieve your information. Please try again in a few minutes. (Cg009)");
    }
}
