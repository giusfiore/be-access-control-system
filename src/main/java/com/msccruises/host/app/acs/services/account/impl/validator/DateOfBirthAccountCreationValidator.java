package com.msccruises.host.app.acs.services.account.impl.validator;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.services.account.AccountCreationRequest;
import com.msccruises.host.app.acs.services.account.BirthDateNotification;
import com.msccruises.host.app.acs.services.account.cache.AccountVerificationInfo;
import com.msccruises.host.app.acs.services.account.cache.RedisAccountVerificationRepository;
import com.msccruises.host.app.acs.services.account.impl.AccountCreationRequestValidator;
import com.msccruises.host.app.acs.services.account.impl.properties.PasswordResetProperties;
import com.msccruises.host.app.acs.utils.TimeUtils;
import com.msccruises.host.app.commons.error.ServiceException;
import com.msccruises.host.app.notification.contract.services.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.TreeSet;

@Slf4j
@Component
public class DateOfBirthAccountCreationValidator implements AccountCreationRequestValidator {

    private final static String TOO_MANY_REQUESTS_MESSAGE =
            "Your sign-up attempts have been temporarily blocked due to too many incorrect birth date entries. " +
            "Please try again after %s. (Cg006)";

    private final PasswordResetProperties.RateLimit rateLimit;
    private final PasswordResetProperties.ExponentialCurve exponentialCurve;

    private final NotificationService notificationService;
    private final RedisAccountVerificationRepository redisRepository;

    public DateOfBirthAccountCreationValidator(
            NotificationService notificationService,
            RedisAccountVerificationRepository redisRepository,
            PasswordResetProperties properties) {
        this.notificationService = notificationService;
        this.redisRepository = redisRepository;
        this.rateLimit = properties.getWrongBirthDate().getRateLimit();
        this.exponentialCurve = properties.getWrongBirthDate().getExponentialCurve();
    }

    @Override
    public int sortingOrder() {return 1;}

    @Override
    public void validate(AccountCreationRequest request, User user) {
        final var now = Instant.now();

        final var slidingWindowOpt = redisRepository.get(user.getId())
                .map(AccountVerificationInfo::getBirthDateSlidingWindow);

        slidingWindowOpt
                .map(AccountVerificationInfo.SlidingWindowLog::getExponentialDecay)
                .filter(now::isBefore)
                .map(decay -> mapToDuration(decay, now))
                .ifPresent(decay -> {
                    throw new ServiceException(
                            "Too many requests with due to wrong birth date for the employee id: " + request.getEmployeeId(),
                            HttpStatus.TOO_MANY_REQUESTS,
                            String.format(TOO_MANY_REQUESTS_MESSAGE, decay));
                });

        if(Objects.equals(request.getDateOfBirth(), user.getDateOfBirth()))
            return;

        final var timestamps = slidingWindowOpt
                .map(AccountVerificationInfo.SlidingWindowLog::getTimestamps)
                .orElse(new TreeSet<>());

        final var counter = countTimestamps(timestamps, now) + 1;

        if(counter <= rateLimit.getMaxAttempts()){
            redisRepository.updateOrCreate(
                    user.getId(),
                    info -> this.addTimestamp(info, now),
                    () -> this.addTimestamp(now));

            throw new ServiceException(
                    "Wrong birth date",
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "The birth date you entered is incorrect. Please verify and try again. (Cg007)");
        }

        final var exponentialDecay = evaluateDecay(counter, now);

        redisRepository.updateOrCreate(
                user.getId(),
                info -> this.addTimestampNUpdateDecay(info, exponentialDecay, now),
                () -> this.addTimestampNUpdateDecay(exponentialDecay, now));

        try {
            notificationService
                    .send(new BirthDateNotification(
                            user.getHostUserInfo().getUiBusinessUnit(),
                            String.valueOf(user.getHostUserInfo().getEmployeeId())
                    ));
        } catch (Exception e) {
            log.error("Could not send notifications to the supervisor recipients", e);
        }

        throw new ServiceException(
                "Too many requests",
                HttpStatus.TOO_MANY_REQUESTS,
                String.format(TOO_MANY_REQUESTS_MESSAGE, mapToDuration(exponentialDecay, now)));
    }

    private Instant evaluateDecay(int counter, Instant now) {
        int effectiveAttempts = counter - rateLimit.getMaxAttempts();

        final var initialDelay = exponentialCurve
                .getInitialDelay()
                .toSeconds();

        final var delay = (long)
                (initialDelay * Math.pow(exponentialCurve.getGrowthFactor(), effectiveAttempts));

        final var maxDelay = exponentialCurve
                .getMaxDelay()
                .toSeconds();

        return now
                .plusSeconds(Math.min(delay, maxDelay));
    }

    private int countTimestamps(TreeSet<Instant> timestamps, Instant now) {

        final var windowStart = now.minus(rateLimit.getWindowSize());

        return timestamps
                .tailSet(windowStart, false)
                .size();
    }

    private AccountVerificationInfo addTimestamp(Instant now){
        return this.addTimestamp(new AccountVerificationInfo(), now);
    }

    private AccountVerificationInfo addTimestamp(AccountVerificationInfo info, Instant now) {
        if(info.getBirthDateSlidingWindow() == null)
            info.setBirthDateSlidingWindow(new AccountVerificationInfo.SlidingWindowLog());

        final var window = info.getBirthDateSlidingWindow();

        window.getTimestamps()
                .add(now);

        return info;
    }

    private AccountVerificationInfo addTimestampNUpdateDecay(Instant exponentialDecay, Instant timestamp) {
        return this.addTimestampNUpdateDecay(
                new AccountVerificationInfo(),
                exponentialDecay,
                timestamp);
    }

    private AccountVerificationInfo addTimestampNUpdateDecay(
            AccountVerificationInfo accountVerificationInfo,
            Instant exponentialDecay,
            Instant timestamp) {

        this.addTimestamp(accountVerificationInfo, timestamp);

        accountVerificationInfo.getBirthDateSlidingWindow()
                .setExponentialDecay(exponentialDecay);

        return accountVerificationInfo;
    }

    private static String mapToDuration(Instant decay, Instant now) {
        final var duration = Duration.between(now, decay);
        return TimeUtils.toString(duration);
    }

}
