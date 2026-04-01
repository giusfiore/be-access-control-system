package com.msccruises.host.app.acs.config.mongo.listener;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClients;
import com.msccruises.host.app.acs.entities.settings.entity.UserSetting;
import org.bson.UuidRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeSaveEvent;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Component
public class MongoSettingPropagator extends AbstractMongoEventListener<UserSetting> {
    private final MongoTemplate mongoTemplate;

    public MongoSettingPropagator(@Value("${spring.data.mongodb.uri}") String mongoUri,
                                  @Value("${spring.data.mongodb.orchestrator}") String databaseName) {
        final var settings = MongoClientSettings
                .builder()
                .applyConnectionString(new ConnectionString(mongoUri))
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .build();

        this.mongoTemplate = new MongoTemplate(MongoClients.create(settings), databaseName);
    }

    @Override
    public void onBeforeSave(BeforeSaveEvent<UserSetting> event) {
        super.onBeforeSave(event);
        final var key = event.getSource().getKey();
        final var uiUser = event.getSource().getUiUser();
        final var employeeId = event.getSource().getEmployeeId();
        final var value = event.getSource().getValue();

        if ("ship-money-balance".equalsIgnoreCase(key))
            updateSetting(uiUser, employeeId, "balance", castBoolean(value));
        else if ("ship-money-inbox".equalsIgnoreCase(key))
            updateSetting(uiUser, employeeId, "inbox", castBoolean(value));
        else if ("ship-money-notification".equalsIgnoreCase(key))
            updateSetting(uiUser, employeeId, "notification", castBoolean(value));
    }

    private boolean castBoolean(String value) {
        try {
            return Boolean.parseBoolean(value);
        } catch (Exception e) {
            return false;
        }
    }

    private void updateSetting(UUID uiUser, @Nullable Integer employeeId, String field, boolean value) {
        final var query = new Query(where("uiUser").is(uiUser));
        final var update = Objects.nonNull(employeeId)
                ? new Update().set(field, value).set("employeeId", employeeId)
                : new Update().set(field, value);

        mongoTemplate.upsert(query, update, "shipMoneySetting");
    }
}
