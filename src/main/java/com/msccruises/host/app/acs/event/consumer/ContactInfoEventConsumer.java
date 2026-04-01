package com.msccruises.host.app.acs.event.consumer;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.event.services.contract.SyncProcessor;
import com.msccruises.host.app.acs.event.services.contract.SyncRepository;
import com.msccruises.hr.messaging.contract.contact.ContactInfoEvent;
import com.msccruises.hr.messaging.contract.contact.ContactInfoEventWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.function.Supplier;

@Slf4j
@Component
public class ContactInfoEventConsumer extends AbstractSyncEventConsumer<ContactInfoEventWrapper, ContactInfoEvent, User> {
    public ContactInfoEventConsumer(SyncRepository<User> syncRepository,
                                    SyncProcessor<User, ContactInfoEventWrapper> syncProcessor) {
        super(syncRepository, syncProcessor);
    }

    @Override
    public boolean interested(ContactInfoEventWrapper eventPayload) {
        if (eventPayload.getPayload() == null) {
            log.info("Payload is null");
            return false;
        }

        if (eventPayload.getPayload().getEmployeeInfo() == null) {
            log.info("EmployeeInfo is null");
            return false;
        }

        if (eventPayload.getPayload().getEmployeeInfo().getUiEmployee() == null) {
            log.info("UiEmployee is null");
            return false;
        }

        return true;
    }

    @Override
    protected UUID extractSyncId(ContactInfoEventWrapper eventPayload) {
        return eventPayload.getPayload().getEmployeeInfo().getUiEmployee();
    }

    @Override
    protected Supplier<User> missingEntitySupplier(ContactInfoEventWrapper eventPayload) {
        return () -> null;
    }
}
