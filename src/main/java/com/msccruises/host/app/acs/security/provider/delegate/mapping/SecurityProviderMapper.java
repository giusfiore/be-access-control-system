package com.msccruises.host.app.acs.security.provider.delegate.mapping;

import com.msccruises.host.app.acs.entities.org.OrganizationLevel;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.host.engagement.Engagement;
import com.msccruises.host.app.acs.security.authentication.HostAppAuthenticationToken;
import com.msccruises.host.app.acs.security.authentication.imp.*;
import org.mapstruct.*;
import org.springframework.lang.NonNull;
import org.springframework.security.access.AuthorizationServiceException;
import org.springframework.security.oauth2.jwt.Jwt;

@Mapper(componentModel = "spring", nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS, imports = {OrganizationLevel.class})
public interface SecurityProviderMapper {
    @Mapping(target = "uiUser", source = "entity.id")
    @Mapping(target = "firstName", source = "entity.firstName")
    @Mapping(target = "lastName", source = "entity.lastName")
    @Mapping(target = "email", expression = "java(entity.getPelagoEmail())")
    @Mapping(target = "uiImage", source = "entity.id")
    TechUserPrincipal toUserPrincipal(User entity);

    @Mapping(target = "uiUser", source = "entity.id")
    @Mapping(target = "firstName", source = "entity.firstName")
    @Mapping(target = "lastName", source = "entity.lastName")
    @Mapping(target = "email", expression = "java(entity.getPelagoEmail())")
    @Mapping(target = "uiImage", source = "entity.id")
    @Mapping(target = "uiEmployee", source = "entity.hostUserInfo.uiEmployee")
    @Mapping(target = "employeeId", source = "entity.hostUserInfo.employeeId")
    @Mapping(target = "lastEngagement", ignore = true)
    @Mapping(target = "actualEngagement", ignore = true)
    @Mapping(target = "nextEngagement", ignore = true)
    @Mapping(target = "position", ignore = true)
    HostTechUserPrincipal toHostUserPrincipal(User entity);


    default HostAppAuthenticationToken toUserAuthentication(@NonNull Jwt jwt, @NonNull User user) {
        final var principal = switch (user.getUserType()) {
            case HOST -> toHostUserPrincipal(user);
            case TECHNICAL -> toUserPrincipal(user);
            case MACHINE -> new SystemUserPrincipal(user.getId());
        };

        return new HostAppAuthenticationToken(jwt, principal);
    }

    private static boolean hasNoEngagement(User user) {
        return user == null ||
               user.getHostUserInfo() == null ||
               user.getHostUserInfo().getEngagements() == null ||
               user.getHostUserInfo().getEngagements().isEmpty();
    }

    @AfterMapping
    default void afterMapping(@NonNull @MappingTarget HostTechUserPrincipal principal, @NonNull User user) {
        if (hasNoEngagement(user))
            throw new AuthorizationServiceException("User has no engagement");

        final var hostUserInfo = user.getHostUserInfo();

        final var lastEngagement = hostUserInfo.getLastEngagement();
        final var actualEngagement = hostUserInfo.getActualEngagement();
        final var nextEngagement = hostUserInfo.getNextEngagement();

        principal.setLastEngagement(toHostEngagement(lastEngagement));
        principal.setActualEngagement(toHostEngagement(actualEngagement));
        principal.setNextEngagement(toHostEngagement(nextEngagement));

        final var position = findPosition(lastEngagement, actualEngagement, nextEngagement);
        if (position == null)
            return;

        principal.setPosition(toPosition(position));
    }

    default com.msccruises.host.app.acs.entities.user.host.Position findPosition(Engagement lastEngagement,
                                                                                 Engagement actualEngagement,
                                                                                 Engagement nextEngagement) {
        if (actualEngagement != null)
            return actualEngagement.getPosition();

        if (lastEngagement != null)
            return lastEngagement.getPosition();

        if (nextEngagement != null)
            return nextEngagement.getPosition();

        return null;
    }

    @Mapping(target = "divisionName", source = "divisionName")
    @Mapping(target = "subDivisionName", source = "subDivisionName")
    @Mapping(target = "departmentName", source = "departmentName")
    @Mapping(target = "subDepartmentName", source = "subDepartmentName")
    @Mapping(target = "jobName", source = "jobName")
    @Mapping(target = "uiDivision", source = "uiDivision")
    @Mapping(target = "uiSubDivision", source = "uiSubDivision")
    @Mapping(target = "uiDepartment", source = "uiDepartment")
    @Mapping(target = "uiSubDepartment", source = "uiSubDepartment")
    @Mapping(target = "uiJob", source = "uiJob")
    Position toPosition(com.msccruises.host.app.acs.entities.user.host.Position position);

    @Mapping(target = "uiShip", source = "uiShip")
    @Mapping(target = "shipName", source = "shipName")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "checkOut", source = "checkOut")
    @Mapping(target = "checkIn", source = "checkIn")
    HostEngagement toHostEngagement(Engagement engagement);
}
