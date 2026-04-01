package com.msccruises.host.app.acs.config.mongo.listener;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClients;
import com.msccruises.host.app.metrics.contract.event.EventType;
import com.msccruises.host.app.metrics.contract.event.MonitoredActionEvent;
import lombok.extern.slf4j.Slf4j;
import org.bson.UuidRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Instant;

import static com.msccruises.host.app.metrics.MonitoringConstant.ACTION_GET;
import static com.msccruises.host.app.metrics.MonitoringConstant.CLUSTER_USER;
import static org.springframework.data.mongodb.core.query.Criteria.where;

@Slf4j
@Component
public class MonitoredActionEventListener {

    private final MongoTemplate mongoTemplate;

    public MonitoredActionEventListener(@Value("${spring.data.mongodb.uri}") String mongoUri,
                                        @Value("${spring.data.mongodb.dashboard}") String databaseName) {
        final var settings = MongoClientSettings
                .builder()
                .applyConnectionString(new ConnectionString(mongoUri))
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .build();

        this.mongoTemplate = new MongoTemplate(MongoClients.create(settings), databaseName);
    }

    @Async
    @EventListener
    public void handleMonitoredActionEvent(MonitoredActionEvent event) {
        try {
            final var eventType = event.getEventType();

            if (!EventType.AFTER.equals(eventType))
                return;

            final var action = event.getAction();
            if (action == null || action.getUiUser() == null)
                return;

            if (!CLUSTER_USER.equals(action.getCluster()))
                return;

            if (!ACTION_GET.equals(action.getAction()))
                return;

            final var query = new Query(where("_id").is(action.getUiUser()));
            final var update = new Update().set("lastLogin", Instant.now());

            mongoTemplate.upsert(query, update, "userInfo");
        } catch (Exception e) {
            log.error("Error processing MonitoredActionEvent", e);
        }
    }

}
