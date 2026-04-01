package com.msccruises.host.app.acs.services.account.impl.delegate;

import com.msccruises.host.app.acs.config.client.pelago.processor.ProcessorProxy;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.services.account.AccountActionResponse;
import com.msccruises.host.app.acs.services.account.impl.DelegatedAccountService;
import com.msccruises.host.app.commons.error.ServiceException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

import static com.msccruises.host.app.acs.Constant.EXPLORA_UI;

@Slf4j
@Component
@AllArgsConstructor
public class ExploraDelegateAccountService implements DelegatedAccountService {
    private final ProcessorProxy processorProxy;

    @Override
    public boolean supports(UUID uiBusinessUnit) {
        return EXPLORA_UI.equals(uiBusinessUnit);
    }

    @Override
    public AccountActionResponse delete(User user) {
        final var employeeId = user.getHostUserInfo().getEmployeeId();
        if(employeeId == null)
            throw new ServiceException(
                    "EmployeeId is null",
                    HttpStatus.BAD_REQUEST);

        processorProxy.deleteOktaAccount(employeeId);
        return new AccountActionResponse();
    }

    @Override
    public AccountActionResponse create(User user) {
        final var employeeId = user.getHostUserInfo().getEmployeeId();
        final var dateOfBirth = user.getDateOfBirth();

        if(employeeId == null || dateOfBirth == null)
            throw new ServiceException(
                    "EmployeeId or birthDate are null",
                    HttpStatus.BAD_REQUEST,
                    "Sorry we could not find your account information. (Cx0017)");

        final var response = processorProxy.createOktaIdentity(
                user.getUiBusinessUnit(),
                employeeId,
                dateOfBirth);

        log.info("END request with result: {}", response);

        if (Boolean.TRUE.equals(response.getSuccess()))
            return new AccountActionResponse(response.getObfuscatedEmail());

        final var httpStatus = HttpStatus.resolve(response.getStatus());
        final var resolvedStatus = httpStatus != null
                ? httpStatus
                : HttpStatus.INTERNAL_SERVER_ERROR;

        final var message = response.getMessage() != null
                ? response.getMessage()
                : "User Creation failed. (Cx0018)";

        throw new ServiceException("User Creation failed", resolvedStatus, message);
    }
}
