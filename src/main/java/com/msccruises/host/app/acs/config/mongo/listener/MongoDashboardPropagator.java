package com.msccruises.host.app.acs.config.mongo.listener;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClients;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.host.engagement.Engagement;
import lombok.extern.slf4j.Slf4j;
import org.bson.UuidRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertEvent;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.lang.Nullable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.UUID;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Slf4j
@Component
public class MongoDashboardPropagator extends AbstractMongoEventListener<User> {
    private final MongoTemplate mongoTemplate;

    public MongoDashboardPropagator(@Value("${spring.data.mongodb.uri}") String mongoUri,
                                    @Value("${spring.data.mongodb.dashboard}") String databaseName) {
        final var settings = MongoClientSettings
                .builder()
                .applyConnectionString(new ConnectionString(mongoUri))
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .build();

        this.mongoTemplate = new MongoTemplate(MongoClients.create(settings), databaseName);
    }

    @Async
    @Override
    public void onBeforeConvert(BeforeConvertEvent<User> event) {
        super.onBeforeConvert(event);
        try {
            final var entity = event.getSource();
            final var userId = entity.getId();
            if (userId == null)
                return;

            final var exploraAccount = entity.hasExploraAccount();
            final var contemporaryAccount = entity.hasContemporaryAccount();
            final var firstName = entity.getFirstName();
            final var lastName = entity.getLastName();
            final var principalType = entity.getUserType();
            final var employeeId = getEmployeeId(entity);
            final var uiBusinessUnit = getBusinessUnit(entity);

            final var query = new Query(where("_id").is(userId));
            final var update = new Update()
                    .set("firstName", firstName)
                    .set("lastName", lastName)
                    .set("principalType", principalType)
                    .set("employeeId", employeeId)
                    .set("exploraAccount", exploraAccount)
                    .set("contemporaryAccount", contemporaryAccount);

            if (uiBusinessUnit != null)
                update.set("uiBusinessUnit", uiBusinessUnit);

            final var currentEngagement = getCurrentEngagement(entity);
            if (currentEngagement != null) {
                update.set("pelagoKey", currentEngagement.getPelagoKey())
                        .set("uiShip", currentEngagement.getUiShip())
                        .set("shipName", currentEngagement.getShipName())
                        .set("checkIn", currentEngagement.getCheckIn())
                        .set("checkOut", currentEngagement.getCheckOut());
            } else {
                // Se non c'è engagement corrente, rimuovi i campi dell'engagement
                update.unset("pelagoKey")
                        .unset("uiShip")
                        .unset("shipName")
                        .unset("checkIn")
                        .unset("checkOut");
            }


            mongoTemplate.upsert(query, update, "userInfo");
            log.debug("User data propagated to dashboard");
        } catch (Exception e) {
            log.error("Error propagating user data to dashboard", e);
        }
    }

    @Nullable
    private UUID getBusinessUnit(User entity) {
        if (entity.getHostUserInfo() == null)
            return null;

        return entity.getHostUserInfo().getUiBusinessUnit() == null
                ? null
                : entity.getHostUserInfo().getUiBusinessUnit();
    }

    private int getEmployeeId(User entity) {
        if (entity.getHostUserInfo() == null)
            return -1;

        return entity.getHostUserInfo().getEmployeeId() == null
                ? -1
                : entity.getHostUserInfo().getEmployeeId();
    }

    @Nullable
    private Engagement getCurrentEngagement(User entity) {
        if (entity.getHostUserInfo() == null) {
            return null;
        }

        return entity.getHostUserInfo().getActualEngagement();
    }
}
