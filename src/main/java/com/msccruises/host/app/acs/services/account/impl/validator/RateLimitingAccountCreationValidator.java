package com.msccruises.host.app.acs.services.account.impl.validator;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.services.account.AccountCreationRequest;
import com.msccruises.host.app.acs.services.account.cache.AccountVerificationInfo;
import com.msccruises.host.app.acs.services.account.cache.RedisAccountVerificationRepository;
import com.msccruises.host.app.acs.services.account.impl.AccountCreationRequestValidator;
import com.msccruises.host.app.acs.services.account.impl.properties.PasswordResetProperties;
import com.msccruises.host.app.commons.error.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.TreeSet;

@Slf4j
@Component
public class RateLimitingAccountCreationValidator implements AccountCreationRequestValidator {

    private final PasswordResetProperties.RateLimit properties;

    private final RedisAccountVerificationRepository redisRepository;

    public RateLimitingAccountCreationValidator(
            RedisAccountVerificationRepository redisRepository,
            PasswordResetProperties properties) {
        this.redisRepository = redisRepository;
        this.properties = properties.getGenericRateLimit();
    }

    @Override
    public int sortingOrder() {return 0;}

    @Override
    public void validate(AccountCreationRequest request, User user) {
        final var now = Instant.now();

        final var timestamps = redisRepository.get(user.getId())
                .map(AccountVerificationInfo::getGenericSlidingWindow)
                .map(AccountVerificationInfo.SlidingWindowLog::getTimestamps)
                .orElse(new TreeSet<>());

        final var counter = countTimestamps(now, timestamps) + 1;

        if(counter > properties.getMaxAttempts()){
            throw new ServiceException(
                    "Too many requests for the employee id: " + request.getEmployeeId(),
                    HttpStatus.TOO_MANY_REQUESTS,
                    "You have made too many requests in a short period. Please wait before trying again. (Cg005)");
        }

        redisRepository.updateOrCreate(
                user.getId(),
                info -> map(info, now),
                () -> map(now));
    }


    private int countTimestamps(Instant now, TreeSet<Instant> timestamps) {

        final var windowStart = now.minus(properties.getWindowSize());

        return timestamps
                .tailSet(windowStart, false)
                .size();
    }

    private AccountVerificationInfo map(AccountVerificationInfo info, Instant now){

        if(info.getGenericSlidingWindow() == null)
            info.setGenericSlidingWindow(new AccountVerificationInfo.SlidingWindowLog());

        info.getGenericSlidingWindow()
                .getTimestamps()
                .add(now);

        return info;
    }

    private AccountVerificationInfo map(Instant now){
        return map(new AccountVerificationInfo(), now);
    }
}
