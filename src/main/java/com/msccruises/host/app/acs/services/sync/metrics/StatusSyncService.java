package com.msccruises.host.app.acs.services.sync.metrics;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClients;
import com.msccruises.host.app.acs.config.client.entra.EntraProxy;
import com.msccruises.host.app.acs.entities.user.ProviderMapping;
import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.utils.LoggingUtils;
import com.msccruises.host.app.commons.error.ServiceException;
import com.msccruises.host.app.metrics.entity.MonitoredStatus;
import com.msccruises.host.app.metrics.entity.Position;
import com.msccruises.host.app.okta.client.properties.OktaGroup;
import com.msccruises.host.app.okta.client.proxy.OktaProxy;
import com.msccruises.host.app.okta.client.services.resolver.OktaGroupResolver;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import lombok.extern.slf4j.Slf4j;
import org.bson.UuidRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.BulkOperations;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Stream;

import static com.msccruises.host.app.acs.Constant.CONTEMPORARY_UI;
import static com.msccruises.host.app.acs.Constant.EXPLORA_UI;
import static com.msccruises.host.app.metrics.MonitoringConstant.CLUSTER_USER;
import static com.msccruises.host.app.metrics.MonitoringConstant.PROPERTY_OKTA_ACCOUNT;

@Slf4j
@Component
public class StatusSyncService {
    public static final String STATUS_SYNC = "Status Sync";
    public static final Instant ONE_YEAR_AGO = Instant.now().minusSeconds(Duration.ofDays(365).toSeconds());
    private static final Instant IN_100_YEAR = Instant.now().plusSeconds(Duration.ofDays(36500).toSeconds());

    private final UserRepository userRepository;
    private final BulkOperations bulkOps;
    private final OktaProxy oktaProxy;
    private final EntraProxy entraProxy;
    private final String oktaGroup;

    public StatusSyncService(
            OktaProxy oktaProxy,
            EntraProxy entraProxy,
            OktaGroupResolver oktaGroupResolver,
            UserRepository userRepository,
            @Value("${spring.data.mongodb.uri}") String mongoUri,
            @Value("${spring.data.mongodb.dashboard}") String databaseName) {
        final var settings = MongoClientSettings
                .builder()
                .applyConnectionString(new ConnectionString(mongoUri))
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .build();
        final var mongoTemplate = new MongoTemplate(MongoClients.create(settings), databaseName);

        this.oktaGroup = oktaGroupResolver.getGroupId(OktaGroup.EXPLORA_HOST);
        this.oktaProxy = oktaProxy;
        this.entraProxy = entraProxy;
        this.bulkOps = mongoTemplate.bulkOps(BulkOperations.BulkMode.UNORDERED, "monitoredStatus");
        this.userRepository = userRepository;
    }

    private static String getMonitoredProperty(UUID uiBusinessUnit) {
        if (EXPLORA_UI.equals(uiBusinessUnit))
            return PROPERTY_OKTA_ACCOUNT;

        if (CONTEMPORARY_UI.equals(uiBusinessUnit))
            return "entra-account";

        throw new ServiceException("Unknown business unit: " + uiBusinessUnit, HttpStatus.BAD_REQUEST);
    }

    public void syncStatus() {
        LoggingUtils.logRetrievingAsset(STATUS_SYNC);

        final var oktaSubject = getOktaSubject();
        log.info("okta info retrieved");
        final var allIds = getAllHostIds();
        final var entraSubject = getEntraSubject();

        LoggingUtils.logFirstStage(STATUS_SYNC);

        final var total = allIds.size();
        final var loggingTotal = Math.round((float) total / 100) * 100;
        for (int current = 0; current < total; current += 100) {
            final var endIndex = Math.min(current + 100, total);
            final var batch = allIds.subList(current, endIndex);
            final var users = userRepository.findAllById(batch);

            final var monitoredStatuses = new ArrayList<>();

            for (User user : users) {
                if (user == null)
                    continue;

                monitoredStatuses.addAll(syncStatusForUser(user, entraSubject, oktaSubject));
            }

            bulkOps.insert(monitoredStatuses);
            final var execute = bulkOps.execute();
            log.debug("Inserted {} statuses expeted insert: {}", execute.getInsertedCount(), monitoredStatuses.size());

            LoggingUtils.logStage(STATUS_SYNC, current, loggingTotal);
        }
    }

    private Map<String, Instant> getOktaSubject() {
        final var subjectMap = new HashMap<String, Instant>();

        oktaProxy.getUsersByGroup(oktaGroup)
                .stream()
                .filter(u -> u.getProfile() != null)
                .filter(u -> u.getProfile().getLogin() != null)
                .filter(u -> u.getCreated() != null)
                .forEach(u -> subjectMap.put(u.getProfile().getLogin(), u.getCreated().toInstant(ZoneOffset.UTC)));

        return subjectMap;
    }

    private Map<String, Instant> getEntraSubject() {
        URI uri = UriComponentsBuilder
                .fromHttpUrl("https://graph.microsoft.com/v1.0/groups")
                .pathSegment("2f4242fc-c3d8-48cb-a1c9-ee8a409b0c87")
                .pathSegment("members")
                .queryParam("$top", 100)
                .queryParam("$select", "givenName,surname,userPrincipalName,id,officeLocation,jobTitle,employeeId,accountEnabled,lastPasswordChangeDateTime,createdDateTime")
                .build()
                .toUri();

        final var subjectMap = new HashMap<String, Instant>();
        while (uri != null) {
            final var members = entraProxy.getMembers(uri);
            uri = members.getNext();

            final var page = members.getResult();
            if (page == null)
                continue;

            page.stream()
                    .filter(i -> i.getUserPrincipalName() != null)
                    .filter(i -> i.getCreatedDateTime() != null)
                    .forEach(i -> subjectMap.put(
                            i.getUserPrincipalName(),
                            i.getCreatedDateTime()));
        }

        return subjectMap;
    }

    private Collection<MonitoredStatus> syncStatusForUser(User user,
                                                          Map<String, Instant> entraSubject,
                                                          Map<String, Instant> oktaSubject) {
        final var providerMappings = user.getProviderMapping();
        ProviderMapping entra = null;
        ProviderMapping okta = null;

        for (final var mapping : providerMappings) {
            if (mapping.getDeprecated())
                continue;

            final var providerKey = mapping.getProviderKey();
            if (ProvidersKey.EXPLORA_OKTA.equals(providerKey))
                okta = mapping;
            else if (ProvidersKey.CONTEMPORARY_ENTRA.equals(providerKey))
                entra = mapping;
        }

        final var monitoredStatuses = new ArrayList<MonitoredStatus>();

        monitoredStatuses.addAll(getMonitoredStatuses(okta, user, oktaSubject));
        monitoredStatuses.addAll(getMonitoredStatuses(entra, user, entraSubject));

        return monitoredStatuses;
    }

    private Collection<MonitoredStatus> getMonitoredStatuses(@Nullable ProviderMapping mapping,
                                                             User user,
                                                             Map<String, Instant> subjectMap) {
        if (mapping == null)
            return List.of(getMonitoredStatus(user, "missing", ONE_YEAR_AGO, IN_100_YEAR));

        final var subject = mapping.getSubject();
        final var status = Boolean.TRUE.equals(mapping.getEnabled())
                ? subject
                : null;

        if (status == null)
            return List.of(getMonitoredStatus(user, "missing", ONE_YEAR_AGO, IN_100_YEAR));
        final var idpCreated = subjectMap.get(subject);
        final var accountCreatedAt = idpCreated != null
                ? idpCreated
                : getFromMapping(mapping);

        return List.of(
                getMonitoredStatus(user, "missing", ONE_YEAR_AGO, accountCreatedAt),
                getMonitoredStatus(user, status, accountCreatedAt, IN_100_YEAR));
    }

    private Instant getFromMapping(ProviderMapping mapping) {
        final var lastEntityChange = mapping.getLastEntityChange();
        final var lastPasswordChange = mapping.getLastPasswordChange();
        final var now = Instant.now();

        return Stream.of(lastEntityChange, lastPasswordChange)
                .filter(Objects::nonNull)
                .min(Instant::compareTo)
                .orElse(now);
    }

    private MonitoredStatus getMonitoredStatus(User user, String status, Instant from, Instant to) {
        final var monitoredStatus = MonitoredStatus.createNew();

        final var uiBusinessUnit = user.getUiBusinessUnit();
        monitoredStatus.setUiBusinessUnit(uiBusinessUnit);
        monitoredStatus.setCluster(CLUSTER_USER);
        monitoredStatus.setMonitoredProperty(getMonitoredProperty(uiBusinessUnit));
        monitoredStatus.setUiMonitoredEntity(user.getId());
        monitoredStatus.setStatus(status);
        monitoredStatus.setPosition(getPosition(user));
        monitoredStatus.setFrom(from);
        monitoredStatus.setTo(to);

        return monitoredStatus;
    }

    private List<UUID> getAllHostIds() {
        return userRepository
                .findAllIdsByUserType(PrincipalType.HOST)
                .stream()
                .map(User::getId)
                .toList();
    }

    private Position getPosition(User user) {
        var hostUserInfo = user.getHostUserInfo();
        if (hostUserInfo == null)
            return new Position();

        final var lastEngagement = hostUserInfo.getLastEngagement();

        if (lastEngagement == null)
            return new Position();


        return getPosition(lastEngagement.getPosition());
    }

    private Position getPosition(com.msccruises.host.app.acs.entities.user.host.Position position) {
        final var positionInfo = new Position();

        positionInfo.setUiDivision(position.getUiDivision());
        positionInfo.setUiSubDivision(position.getUiSubDivision());
        positionInfo.setUiDepartment(position.getUiDepartment());
        positionInfo.setUiSubDepartment(position.getUiSubDepartment());
        positionInfo.setUiJob(position.getUiJob());

        return positionInfo;
    }
}
