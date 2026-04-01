package com.msccruises.host.app.acs.event.consumer;

import com.msccruises.host.app.acs.config.client.host.AssetCluster;
import com.msccruises.host.app.acs.config.client.host.CoreProxy;
import com.msccruises.host.app.acs.config.client.pelago.crew.CrewProxy;
import com.msccruises.host.app.acs.entities.settings.service.SettingService;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.event.services.contract.SyncProcessor;
import com.msccruises.host.app.acs.services.groups.GroupService;
import com.msccruises.host.app.acs.services.job.JobTriggerService;
import com.msccruises.host.app.acs.services.sync.engagement.EngagementSyncService;
import com.msccruises.hr.messaging.contract.EventTypes;
import com.msccruises.hr.messaging.contract.employee.EmployeeEvent;
import com.msccruises.hr.messaging.contract.employee.EmployeeEventWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

@Slf4j
@Component
public class EmployeeEventConsumer extends AbstractSyncEventConsumer<EmployeeEventWrapper, EmployeeEvent, User> {
    private final UserRepository userRepository;
    private final EngagementSyncService engagementSyncService;
    private final GroupService groupService;
    private final CoreProxy coreProxy;
    private final JobTriggerService jobTriggerService;
    private final SettingService settingService;
    private final CrewProxy crewProxy;

    public EmployeeEventConsumer(SyncProcessor<User, EmployeeEventWrapper> syncProcessor,
                                 UserRepository userRepository,
                                 EngagementSyncService engagementSyncService,
                                 GroupService groupService, CoreProxy coreProxy,
                                 JobTriggerService jobTriggerService,
                                 SettingService settingService,
                                 CrewProxy crewProxy) {
        super(userRepository, syncProcessor);
        this.userRepository = userRepository;
        this.engagementSyncService = engagementSyncService;
        this.groupService = groupService;
        this.coreProxy = coreProxy;
        this.jobTriggerService = jobTriggerService;
        this.settingService = settingService;
        this.crewProxy = crewProxy;
    }

    @Override
    public boolean interested(EmployeeEventWrapper eventPayload) {
        if (eventPayload.getPayload() == null) {
            log.info("Payload is null");
            return false;
        }

        if (eventPayload.getPayload().getUiEmployee() == null) {
            log.info("uiEmployee is null");
            return false;
        }

        if (eventPayload.getPayload().getEmployeeId() == null) {
            log.info("employeeId is null");
            return false;
        }

        final var firstName = eventPayload.getPayload().getFirstName();
        if (firstName != null && firstName.startsWith("XXTEST")) {
            log.info("AUTOMATIC TEST USER... skipping");
            return false;
        }

        return true;
    }

    @Override
    protected UUID extractSyncId(EmployeeEventWrapper eventPayload) {
        return eventPayload.getPayload().getUiEmployee();
    }

    @Override
    protected Supplier<User> missingEntitySupplier(EmployeeEventWrapper eventPayload) {
        return () -> {
            final var uiBusinessUnit = eventPayload.getUiBusinessUnit();
            final var eventType = eventPayload.getEventType();
            if (shouldNotBeCreated(eventType))
                return null;

            final var payload = eventPayload.getPayload();
            final var employeeId = payload.getEmployeeId();
            final var uiEmployee = payload.getUiEmployee();

            // START WORKAROUND
            // This part of code is needed to avoid duplication of employeeId
            // Pelago staging area create a user multiple time changing the uiEmployee
            // but with the same employeeID
            final var user = userRepository
                    .findByEmployeeId(employeeId);
            if (user.isPresent()) {
                user.get().getHostUserInfo().setUiEmployee(uiEmployee);
                requestContactInfoPropagation(employeeId, uiBusinessUnit);
                return userRepository.save(user.get());
            }
            // END WORKAROUND

            log.info("Creating new user with uiEmployee: {} and employeeId: {}", uiEmployee, employeeId);
            final var savedUser = userRepository.save(
                    User.createHostUser(
                            payload.getFirstName(),
                            payload.getLastName(),
                            payload.getUiBusinessUnit(),
                            uiEmployee,
                            employeeId,
                            payload.getDOB()));

            try {
                log.info("Adding user with uiEmployee: {} and employeeId: {} to host group of {} bu", uiEmployee, employeeId, uiBusinessUnit);
                groupService.addUserToHostGroup(uiBusinessUnit, savedUser.getId());
            } catch (Exception e) {
                log.error("Cannot add user to host group: " + e.getMessage(), e);
            }

            try {
                log.info("Initialize setting for new user");
                settingService.initializeSettings(savedUser.getId(), employeeId);
            } catch (Exception e) {
                log.error("Cannot initialize user setting " + e.getMessage(), e);
            }

            log.info("Syncing engagement new user with uiEmployee: {} and employeeId: {}", uiEmployee, employeeId);
            final var completeUser = engagementSyncService.syncEngagement(savedUser);

            try {
                coreProxy.initializeUserPhoto(completeUser.getId(), uiEmployee, AssetCluster.USER);
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }

            jobTriggerService.triggerIdpJob(uiBusinessUnit, employeeId);

            requestContactInfoPropagation(employeeId, uiBusinessUnit);

            return userRepository
                    .findBySyncId(uiEmployee)
                    .orElse(completeUser);
        };
    }

    private boolean shouldNotBeCreated(EventTypes eventType) {
        return switch (eventType) {
            case SYNC, CREATION, UPDATE -> false;
            case DELETION, RESTORATION, ARCHIVAL -> true;
        };
    }

    private void requestContactInfoPropagation(Integer employeeId, UUID uiBusinessUnit) {
        try {
            crewProxy.requestUserPropagation(
                    Set.of(employeeId),
                    Set.of(CrewProxy.Events.CONTACT),
                    uiBusinessUnit);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }
}
