package com.msccruises.host.app.acs.services.users.impl;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.metrics.contract.ActionInfo;
import com.msccruises.host.app.metrics.service.MonitoringService;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import com.msccruises.host.app.resource.server.authentication.ClientType;
import com.msccruises.host.app.resource.server.authentication.mock.MockingOwner;
import lombok.AllArgsConstructor;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.msccruises.host.app.metrics.MonitoringConstant.ACTION_GET;
import static com.msccruises.host.app.metrics.MonitoringConstant.CLUSTER_USER;
import static org.springframework.data.mongodb.core.query.Criteria.where;

@Component
@AllArgsConstructor
public class UserLoginMonitoringService {
    private final MonitoringService monitoringService;
    private final MongoTemplate mongoTemplate;

    public void registerLogin(User user) {
        final var clientType = AuthenticatedUserInfo.getClientType();
        final var externalSubject = AuthenticatedUserInfo.getExternalSubject();
        final var mockingOwner = AuthenticatedUserInfo.getMockingOwner();

        registerKpi(user, mockingOwner);

        final var uiActor = mockingOwner == null
                ? user.getId()
                : mockingOwner.uiOwner();

        registerLastLogin(uiActor, externalSubject, clientType);
    }

    private void registerKpi(User user, MockingOwner mockingOwner) {
        final var uiBusinessUnit = AuthenticatedUserInfo.getUiBusinessUnit();
        if(AuthenticatedUserInfo.isMocked()
                && !user.hasValidProvider(uiBusinessUnit))
            return;

        monitoringService.monitorActionForCurrentUser(
                new ActionInfo(
                        CLUSTER_USER,
                        ACTION_GET,
                        user.getId(),
                        getMetadata(mockingOwner),
                        Set.copyOf(AuthenticatedUserInfo.getScopesId())));
    }


    private Map<String, Object> getMetadata(MockingOwner mockingOwner) {
        if (mockingOwner == null)
            return Map.of();

        return Map.of(
                "uiMockingOwner", mockingOwner.uiOwner(),
                "mockingOwnerFullName", mockingOwner.fullName());
    }

    private void registerLastLogin(UUID uiActor,
                                   String externalSubject,
                                   ClientType clientType) {
        final var field = switch (clientType) {
            case APP -> "lastAppLogin";
            case DASHBOARD -> "lastDashboardLogin";
            case MACHINE -> "lastMachineLogin";
        };

        final var value = Instant.now();
        final var query = new Query(where("_id").is(uiActor));

        final var arrayFilterDoc = new Document("$or", List.of(
                new Document("elem.externalId", externalSubject),
                new Document("elem.subject", externalSubject)));

        final var update = new Update()
                .set("providerMapping.$[elem]." + field, value)
                .filterArray("elem", arrayFilterDoc);

        mongoTemplate.updateFirst(query, update, User.class);
    }
}
