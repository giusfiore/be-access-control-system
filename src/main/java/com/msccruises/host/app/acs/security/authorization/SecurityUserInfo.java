package com.msccruises.host.app.acs.security.authorization;

import com.msccruises.host.app.acs.entities.user.User;
import lombok.Getter;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Getter
public class SecurityUserInfo{

    @NonNull
    private final User user;

    @Nullable
    private MockingOwner mockingOwner;

    public SecurityUserInfo(@NonNull User user){
        this.user = user;
    }

    public SecurityUserInfo(@NonNull User user, @NonNull User mockingOwner, @Nullable Instant mockedUntil){
        this.user = user;

        final var uiOwner = mockingOwner.getId();
        final var fullName = mockingOwner.getFullName();

        final var until = mockedUntil == null
                ? plusHundredYears()
                : mockedUntil;

        this.mockingOwner = new MockingOwner(uiOwner, until.toString(), fullName);
    }

    private Instant plusHundredYears(){
        final var seconds = ChronoUnit.CENTURIES.getDuration().getSeconds();
        return Instant.now().plusSeconds(seconds);
    }

}
