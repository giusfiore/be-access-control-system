package com.msccruises.host.app.acs.config.mongo.listener;

import com.msccruises.host.app.acs.entities.user.User;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertEvent;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class MongoFullNameUpdater extends AbstractMongoEventListener<User> {
    @Override
    public void onBeforeConvert(BeforeConvertEvent<User> event) {
        super.onBeforeConvert(event);
        final var entity = event.getSource();

        if (StringUtils.hasText(entity.getFirstName()) && StringUtils.hasText(entity.getLastName()))
            entity.setFullNameSearchable(entity.getFirstName() + " " + entity.getLastName() + " " + entity.getFirstName());
        else if (StringUtils.hasText(entity.getFirstName()))
            entity.setFullNameSearchable(entity.getFirstName());
        else if (StringUtils.hasText(entity.getLastName()))
            entity.setFullNameSearchable(entity.getLastName());
        else
            entity.setFullNameSearchable(null);
    }
}
