package com.msccruises.host.app.acs.services.account.impl.validator;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.services.account.AccountCreationRequest;
import com.msccruises.host.app.acs.services.account.VerificationCodeNotification;
import com.msccruises.host.app.acs.services.account.cache.AccountVerificationInfo;
import com.msccruises.host.app.acs.services.account.cache.AccountVerificationRepository;
import com.msccruises.host.app.acs.services.account.impl.AccountCreationRequestValidator;
import com.msccruises.host.app.acs.services.account.impl.properties.PasswordResetProperties;
import com.msccruises.host.app.acs.utils.MailUtils;
import com.msccruises.host.app.commons.error.ServiceException;
import com.msccruises.host.app.notification.contract.services.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

import static com.msccruises.host.app.acs.Constant.EXPLORA_UI;

@Slf4j
@Component
public class VerificationCodeAccountCreationValidator implements AccountCreationRequestValidator {

    private final NotificationService notificationService;

    private final PasswordResetProperties.RateLimit properties;

    private final AccountVerificationRepository redisRepository;

    public VerificationCodeAccountCreationValidator(
            NotificationService notificationService,
            PasswordResetProperties verificationProperties,
            AccountVerificationRepository redisRepository) {
        this.notificationService = notificationService;
        this.properties = verificationProperties.getVerificationCode();
        this.redisRepository = redisRepository;
    }

    @Override
    public int sortingOrder() {return 2;}

    @Override
    public void validate(AccountCreationRequest request, User user) {

        final var uiBusinessUnit = user.getUiBusinessUnit();
        if(EXPLORA_UI.equals(uiBusinessUnit)){
            return;
        }

        if(user.isUnsigned())
            return;

        final var requestVerificationCode = request.getVerificationCode();

        if(requestVerificationCode == null){
            final var obfuscatedMail = registerVerificationCode(user);
            throw new ServiceException(
                    "Verification code is missing",
                    HttpStatus.CREATED,
                    "A verification code has been sent to your email " + obfuscatedMail);
        }

        final var bucketOpt = redisRepository.get(user.getId())
                .map(AccountVerificationInfo::getVerificationCodeBucket);

        final var verificationCode = bucketOpt
                .map(AccountVerificationInfo.Bucket::getVerificationCode)
                .orElse(null);

        final var tokens = bucketOpt
                .map(AccountVerificationInfo.Bucket::getTokens)
                .orElse(0);

        final var isExpired = bucketOpt
                .map(AccountVerificationInfo.Bucket::getExpirationTime)
                .filter(expiration -> !expiration.isAfter(Instant.now()))
                .isPresent();

        if(tokens <= 0 || isExpired){
            throw new ServiceException(
                    "Verification code is expired or to many attempts with a wrong code",
                    HttpStatus.TOO_MANY_REQUESTS,
                    "The current verification code is no longer valid, please generate a new one. (Cg002)");
        }

        if(!requestVerificationCode.equals(verificationCode)){
            redisRepository.consumeToken(user.getId());
            throw new ServiceException(
                    "Verification code is wrong",
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "The verification code you entered is incorrect. Please check it and try again. (Cg008)");
        }

    }


    private String registerVerificationCode(User user) {

        final var verificationCode = ThreadLocalRandom
                .current()
                .nextInt(100000, 1000000);

        final var primaryMail = user
                .getPrimaryEmail()
                .orElseThrow(() ->
                        new ServiceException(
                                "No primary email found for employeeId: " + user.getHostUserInfo().getEmployeeId(),
                                HttpStatus.NOT_FOUND,
                                "Sorry we could not find a primary email for your account. (Cg003)"));

        final var bucket = new AccountVerificationInfo.Bucket(
                verificationCode,
                Instant.now().plus(properties.getWindowSize()),
                properties.getMaxAttempts());

        redisRepository.updateOrCreate(
                user.getId(),
                info -> map(info, bucket),
                () -> map(bucket));

        try {
            notificationService
                    .send(new VerificationCodeNotification(
                            user.getUiBusinessUnit(),
                            user.getFullName(),
                            String.valueOf(properties.getWindowSize().toMinutes()),
                            primaryMail.getEmail(),
                            String.valueOf(verificationCode)
                    ));
        } catch (Exception e) {
            final var obfuscatedEmail = MailUtils.obfuscateEmail(primaryMail.getEmail());
            log.error(
                    String.format("Error sending verification code to the user: %s", user.getId()),
                    e);
            throw new ServiceException(
                    "Error sending verification code to the user: " + user.getId(),
                    HttpStatus.BAD_GATEWAY,
                    e,
                    String.format("Sorry, there was a problem sending the verification code to the email %s. (Cg004)", obfuscatedEmail));
        }

        return MailUtils.obfuscateEmail(primaryMail.getEmail());
    }

    private AccountVerificationInfo map(AccountVerificationInfo info, AccountVerificationInfo.Bucket bucket){
        info.setVerificationCodeBucket(bucket);
        return info;
    }

    private AccountVerificationInfo map(AccountVerificationInfo.Bucket bucket){
        return AccountVerificationInfo.builder()
                .verificationCodeBucket(bucket)
                .build();
    }
}
