package com.msccruises.host.app.acs.event.services.processor;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.host.HostUserInfo;
import com.msccruises.host.app.acs.event.services.contract.SyncProcessor;
import com.msccruises.host.app.acs.event.services.contract.dto.Action;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncChange;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncRequest;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncResult;
import com.msccruises.host.app.acs.event.services.processor.utils.SyncUtils;
import com.msccruises.host.app.acs.services.groups.GroupService;
import com.msccruises.hr.messaging.contract.employee.EmployeeEvent;
import com.msccruises.hr.messaging.contract.employee.EmployeeEventWrapper;
import lombok.AllArgsConstructor;
import org.springframework.core.annotation.Order;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Order(0)
@Component
@AllArgsConstructor
public class EmployeeSyncService implements SyncProcessor<User, EmployeeEventWrapper> {
    private final GroupService groupService;

    @NonNull
    @Override
    public SyncResult<User> apply(@NonNull SyncRequest<User, EmployeeEventWrapper> syncRequest) {
        final var user = syncRequest.entity();
        final var event = syncRequest.event().getPayload();

        final var type = syncRequest.type();

        final var changes = switch (type) {
            case DATA_UPDATE, DATA_SYNC -> createUser(event, user);
            case DATA_REMOTION -> deleteUser(user);
        };

        return new SyncResult<>(user, changes);
    }

    @NonNull
    private Collection<SyncChange> deleteUser(User user) {
        final var wasDeleted = user.getIsDeleted();
        if (Boolean.TRUE.equals(wasDeleted))
            return Collections.emptyList();

        user.setIsDeleted(true);

        final var change = new SyncChange("isDeleted", Action.UPDATE, true, false);
        return List.of(change);
    }

    @NonNull
    private Collection<SyncChange> createUser(EmployeeEvent event, User user) {
        final var changes = new ArrayList<SyncChange>();

        final var nameChanges = SyncUtils.compareAndGetMessage(
                "user.firstName",
                user.getFirstName(),
                event.getFirstName());
        if (nameChanges != null) {
            changes.add(nameChanges);
            user.setFirstName(event.getFirstName());
        }

        final var lastNameChanges = SyncUtils.compareAndGetMessage(
                "user.lastName",
                user.getLastName(),
                event.getLastName());
        if (lastNameChanges != null) {
            changes.add(lastNameChanges);
            user.setLastName(event.getLastName());
        }

        final var gender = event.getGender() == null
                ? null
                : event.getGender().getDescription();
        final var genderChanges = SyncUtils.compareAndGetMessage(
                "user.gender",
                user.getGender(),
                gender);
        if (genderChanges != null) {
            changes.add(genderChanges);
            user.setGender(gender);
        }

        final var dateOfBirth = event.getDOB();
        final var dateOfBirthChange = SyncUtils.compareAndGetMessage(
                "user.dateOfBirth",
                user.getDateOfBirth(),
                dateOfBirth);
        if (dateOfBirthChange != null) {
            changes.add(dateOfBirthChange);
            user.setDateOfBirth(dateOfBirth);
        }

        if (user.getHostUserInfo() == null)
            user.setHostUserInfo(new HostUserInfo());

        final var hostUserInfo = user.getHostUserInfo();

        final var employeeIdChanges = SyncUtils.compareAndGetMessage(
                "user.hostUserInfo.employeeId",
                hostUserInfo.getEmployeeId(),
                event.getEmployeeId());
        if (employeeIdChanges != null) {
            changes.add(employeeIdChanges);
            hostUserInfo.setEmployeeId(event.getEmployeeId());
        }

        final var userId = user.getId();
        final var actualBu = hostUserInfo.getUiBusinessUnit();
        final var newBu = event.getUiBusinessUnit();
        final var businessUnitChange = SyncUtils.compareAndGetMessage(
                "user.hostUserInfo.uiBusinessUnit",
                actualBu,
                newBu);
        if (businessUnitChange != null) {
            changes.add(businessUnitChange);
            hostUserInfo.setUiBusinessUnit(newBu);

            groupService.removeUserFromHostGroup(actualBu, userId);
            groupService.addUserToHostGroup(newBu, userId);
        }

        final var uiEmployeeChanges = SyncUtils.compareAndGetMessage(
                "user.hostUserInfo.uiEmployee",
                hostUserInfo.getUiEmployee(),
                event.getUiEmployee());
        if (uiEmployeeChanges != null) {
            changes.add(uiEmployeeChanges);
            hostUserInfo.setUiEmployee(event.getUiEmployee());
        }

        return changes;
    }
}
