package com.msccruises.host.app.acs.services.users;

import com.msccruises.host.app.acs.services.engagement.dto.PersonalInfoUpdateDto;
import com.msccruises.host.app.acs.services.engagement.dto.PersonalInfoUpdateResultDto;
import com.msccruises.host.app.acs.services.users.dto.user.SelfUserDto;
import jakarta.validation.Valid;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.UUID;

public interface UserSelfService {
    SelfUserDto getUserInfo(Boolean startSession);

    UUID uploadUserPhoto(MultipartFile file);

    void handleDeleteRequest();

    boolean alreadySeen(UUID uiUser, LocalDate pelagoActual, LocalDate pelagoLowerBound);

    PersonalInfoUpdateResultDto updatePersonalInfo(@Valid PersonalInfoUpdateDto request);
}
