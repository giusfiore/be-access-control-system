package com.msccruises.host.app.acs.services.users.dto.user;

import com.msccruises.host.app.acs.services.users.dto.user.nested.EmailDto;
import com.msccruises.host.app.acs.services.users.dto.user.nested.UserLanguageDto;
import com.msccruises.host.app.acs.services.users.location.dto.UserLocationInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Getter
@Setter
@NoArgsConstructor
public class SelfUserDto extends UserDto {
    @Schema(description = "Dto with information on the location of the user")
    private UserLocationInfo locationInfo;

    @Schema(description = "List of languages known by the user")
    private List<UserLanguageDto> languages;

    @Schema(description = "Address of the user")
    private AddressDto address;

    /**
     * @deprecated Use {@link #getHostUserInfo()} instead
     */
    @Deprecated(forRemoval = true)
    public String getJobTitle() {
        final var hostUserInfo = getHostUserInfo();
        if (hostUserInfo == null)
            return null;

        final var engagement = hostUserInfo.getEngagement();
        if (engagement == null)
            return null;

        final var position = engagement.getPosition();
        if (position == null)
            return null;

        return position.getJobName();
    }

    /**
     * @deprecated Use {@link #getMails()} instead
     */
    @Deprecated(forRemoval = true)
    public Collection<String> getEmails() {
        final var mails = getMails();
        if (mails == null)
            return List.of();

        return mails
                .stream()
                .filter(Objects::nonNull)
                .map(EmailDto::getEmail)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    /**
     * @deprecated Use {@link #getUiUser()} instead
     */
    @Deprecated(forRemoval = true)
    public UUID getImage() {
        return getUiUser();
    }

    /**
     * @deprecated Use {@link #getUiUser()} instead
     */
    @Deprecated(forRemoval = true)
    public boolean getPublicPhoto() {
        return true;
    }

    /**
     * @deprecated Use {@link #getUiUser()} instead
     */
    @Deprecated(forRemoval = true)
    public UUID getUid() {
        return getUiUser();
    }
}
