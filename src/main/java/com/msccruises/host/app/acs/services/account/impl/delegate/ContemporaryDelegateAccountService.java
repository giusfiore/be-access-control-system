package com.msccruises.host.app.acs.services.account.impl.delegate;

import com.msccruises.host.app.acs.config.client.iga.IgaProxy;
import com.msccruises.host.app.acs.config.client.pelago.crew.CrewProxy;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.contact.Mail;
import com.msccruises.host.app.acs.services.account.AccountActionResponse;
import com.msccruises.host.app.acs.services.account.impl.DelegatedAccountService;
import com.msccruises.host.app.acs.services.account.impl.properties.PasswordResetProperties;
import com.msccruises.host.app.acs.utils.MailUtils;
import com.msccruises.host.app.acs.utils.TimeUtils;
import com.msccruises.host.app.commons.error.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static com.msccruises.host.app.acs.Constant.CONTEMPORARY_UI;
import static org.springframework.http.HttpStatus.BAD_GATEWAY;


@Component
public class ContemporaryDelegateAccountService implements DelegatedAccountService {

    private static final Logger log = LoggerFactory.getLogger(ContemporaryDelegateAccountService.class);
    private final IgaProxy igaProxy;
    private CrewProxy crewProxy;

    private final PasswordResetProperties.IgaBatch properties;

    public ContemporaryDelegateAccountService(IgaProxy igaProxy, PasswordResetProperties properties) {
        this.igaProxy = igaProxy;
        this.properties = properties.getIgaBatch();
    }

    @Override
    public boolean supports(UUID uiBusinessUnit) {
        return CONTEMPORARY_UI.equals(uiBusinessUnit);
    }

    @Override
    public AccountActionResponse delete(User user) {
        throw new ServiceException("Deletion not supported", HttpStatus.BAD_REQUEST);
    }

    @Override
    public AccountActionResponse create(User user) {

        final var primaryMail = verifyPrimaryMail(
                user.getPrimaryEmailWithValidateDateCheck(),
                user.getHostUserInfo().getEmployeeId(),
                user.getHostUserInfo().getUiBusinessUnit());

        final var employeeId = user
                .getHostUserInfo()
                .getEmployeeId();

        final var adsAccount = tryCatch(
                () -> igaProxy.getIgaIdByEmployeeId(employeeId),
                "Sorry, an error has occurred during the identity and access manager orchestration. (Cm007)");

        if (adsAccount == null)
            throw new ServiceException(
                    "Could not find an identity for the user: " + employeeId,
                    BAD_GATEWAY,
                    "We could not find your user identity. (Cm001)");

        final var processId = tryCatch(
                () -> igaProxy.resetPassword(UUID.fromString(adsAccount)),
                "Sorry, an error has occurred during the identity and access manager orchestration. (Cm008)")
                .getProcessId();

        if (processId == null)
            throw new ServiceException(
                    String.format("No process id generated for the user: %s from the identity manager", employeeId),
                    BAD_GATEWAY,
                    "The identity manager did not generate a process id. (Cm002)");

        log.info("Contemporary password reset ORCHESTRATION on employee id: {} has completed. Process id: {}",
                employeeId, processId);

        return new AccountActionResponse(
                MailUtils.obfuscateEmail(primaryMail));
    }

    private String verifyPrimaryMail(Optional<Mail> primaryMailOpt, Integer employeeId, UUID uiBusinessUnit) {

        final var primaryMail = primaryMailOpt
                .orElseThrow(() -> {
                        selfHeal(employeeId, uiBusinessUnit);
                        return new ServiceException(
                                String.format("No primary email found for employeeId: %s", employeeId),
                                HttpStatus.NOT_FOUND,
                                "If this is your first time receiving this error, try again in 2 minutes. (Cm003)");
                });

        final var validationDate = Optional.ofNullable(primaryMail.getValidationDate())
                .orElseThrow(() ->
                        new ServiceException(
                                String.format("No email validation date found for employeeId: %s", employeeId),
                                HttpStatus.NOT_FOUND,
                                "Sorry we could not find an email validation date for your account. (Cm004)"));

        final var primaryRecipient = Optional.ofNullable(primaryMail.getEmail())
                .orElseThrow(() ->
                        new ServiceException(
                                String.format("No email recipient found for employeeId: %s", employeeId),
                                HttpStatus.NOT_FOUND,
                                "Sorry we could not find an email for your account. (Cm005)"));

        final var now = ZonedDateTime.now(properties.getTimezone());

        Instant lastBatchStart = lastBatchStart(now);

        if (!validationDate.isBefore(lastBatchStart)) {
            String waitPeriod = waitPeriod(now);

            throw new ServiceException(
                    String.format("Email validation date is not before the last batch start date for employeeId: %s", employeeId),
                    HttpStatus.BAD_REQUEST,
                    String.format("Sorry we could not validate your email, please try after: %s (Cm006)", waitPeriod));
        }


        return primaryRecipient;
    }

    private Instant lastBatchStart(ZonedDateTime now) {
        final var batchStart = properties.getStart();

        final var lastBatchStartDate = now.toLocalTime().isBefore(batchStart)
                ? now.toLocalDate().minusDays(1)
                : now.toLocalDate();

        return ZonedDateTime.of(
                lastBatchStartDate,
                batchStart,
                properties.getTimezone()).toInstant();
    }

    private String waitPeriod(ZonedDateTime now) {
        final var batchEndTime = properties
                .getStart()
                .plus(properties.getDuration());

        final var batchEndDate = now.toLocalTime().isBefore(batchEndTime)
                ? now.toLocalDate()
                : now.toLocalDate().plusDays(1);

        final var batchEnd = ZonedDateTime.of(
                batchEndDate,
                batchEndTime,
                properties.getTimezone());

        return TimeUtils.toString(Duration.between(now, batchEnd));
    }

    private <T> T tryCatch(
            Supplier<T> supplier,
            String message){
        try{
            return supplier.get();
        }
        catch(Exception e){
            log.error(message, e);
            throw new ServiceException(
                    e.getMessage(),
                    BAD_GATEWAY,
                    e,
                    message);
        }
    }

    private void selfHeal(Integer employeeId, UUID businessUnitUUID) {
        try {
            crewProxy.requestUserPropagation(employeeId, businessUnitUUID);
        } catch (Exception e) {
            log.error("Error while self healing employeeId: {}", employeeId, e);
        }
    }
}
