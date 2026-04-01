package com.msccruises.host.app.acs.services.sync.metrics;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClients;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.entities.user.host.engagement.Engagement;
import com.msccruises.host.app.acs.utils.LoggingUtils;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import org.bson.UuidRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.msccruises.host.app.acs.Constant.CONTEMPORARY_UI;
import static com.msccruises.host.app.acs.Constant.EXPLORA_UI;
import static org.springframework.data.mongodb.core.query.Criteria.where;

@Component
public class ActionsSyncService {
    public static final UUID EXPLORA_ASHORE = UUID.fromString("dca0d6b5-323a-441b-9552-818f6f502c8a");
    public static final UUID CONTEMPORARY_ASHORE = UUID.fromString("8fdb222d-a14a-4407-aa9f-810b49caa980");
    public static final UUID EXPLORA_OVERALL = UUID.fromString("e10cf11e-d5b9-46bc-a238-d74f76973b82");
    public static final UUID CONTEMPORARY_OVERALL = UUID.fromString("459de0ea-3ecd-4780-ac82-93305c7b3b1d");
    public static final String ACTION_SYNC = "Action Sync";

    private final UserRepository userRepository;
    private final MongoTemplate mongoTemplate;

    public ActionsSyncService(UserRepository userRepository,
                              @Value("${spring.data.mongodb.uri}") String mongoUri,
                              @Value("${spring.data.mongodb.dashboard}") String databaseName) {
        final var settings = MongoClientSettings
                .builder()
                .applyConnectionString(new ConnectionString(mongoUri))
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .build();

        this.mongoTemplate = new MongoTemplate(MongoClients.create(settings), databaseName);
        this.userRepository = userRepository;
    }

    @Async
    public void syncActions() {
        LoggingUtils.logRetrievingAsset(ACTION_SYNC);

        final var allIds = userRepository
                .findAllIds()
                .stream()
                .map(User::getId)
                .toList();

        LoggingUtils.logFirstStage(ACTION_SYNC);
        final var total = allIds.size();
        final var loggingTotal = Math.round((float) total / 100) * 100;
        for (int current = 0; current < total; current += 100) {
            final var endIndex = Math.min(current + 100, total);
            final var batch = allIds.subList(current, endIndex);
            final var users = userRepository.findAllById(batch);

            for (User user : users) {
                if (user == null)
                    continue;

                final var userType = user.getUserType();
                if (PrincipalType.HOST.equals(userType))
                    syncActionsForHost(user);
                else
                    syncActionsForNonHost(user.getId());
            }

            LoggingUtils.logStage(ACTION_SYNC, current, loggingTotal);
        }
    }

    private void syncActionsForNonHost(UUID userId) {
        final var query = new Query(where("uiUser").is(userId));
        mongoTemplate.remove(query, "monitoredAction");
    }

    private void syncActionsForHost(User user) {
        final var engagementData = user
                .getHostUserInfo()
                .getEngagements()
                .stream()
                .map(this::mapToEngagementData)
                .sorted(Comparator.comparing(EngagementData::checkIn))
                .toList();

        final var expandedEngagementData = engagementData.isEmpty()
                ? createDefaultEngagementList(user)
                : expandEngagementDataWithGaps(engagementData);

        for (final var data : expandedEngagementData) {
            final var uiBusinessUnit = data.uiBusinessUnit();
            final var checkIn = data.checkIn();
            final var checkOut = data.checkOut();
            final var query = new Query(new Criteria()
                    .andOperator(
                            where("uiUser").is(user.getId()),
                            where("uiBusinessUnit").is(uiBusinessUnit),
                            where("timestamp").gte(checkIn).lte(checkOut)
                    ));

            final var scopes = getScope(uiBusinessUnit, data.uiShip());

            final var updateDefinition = new Update()
                    .set("scopes", scopes)
                    .set("usedBu", uiBusinessUnit);

            mongoTemplate.updateMulti(query, updateDefinition, "monitoredAction");
        }
    }

    private Set<UUID> getScope(UUID uiBusinessUnit, UUID uiShip) {
        if (uiShip == null) {
            if (EXPLORA_UI.equals(uiBusinessUnit))
                return Set.of(EXPLORA_OVERALL, EXPLORA_ASHORE);
            else if (CONTEMPORARY_UI.equals(uiBusinessUnit))
                return Set.of(CONTEMPORARY_OVERALL, CONTEMPORARY_ASHORE);
            else throw new IllegalArgumentException("Invalid uiBusinessUnit: " + uiBusinessUnit);
        }

        if (EXPLORA_UI.equals(uiBusinessUnit))
            return Set.of(EXPLORA_OVERALL, uiShip);
        else if (CONTEMPORARY_UI.equals(uiBusinessUnit))
            return Set.of(CONTEMPORARY_OVERALL, uiShip);
        else throw new IllegalArgumentException("Invalid uiBusinessUnit: " + uiBusinessUnit);
    }

    /**
     * Maps an Engagement entity to EngagementData record
     */
    private EngagementData mapToEngagementData(Engagement engagement) {
        return new EngagementData(
                engagement.getCheckIn().atStartOfDay().toInstant(ZoneOffset.UTC),
                engagement.getCheckOut().plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC),
                engagement.getUiShip(),
                engagement.getUiBusinessUnit()
        );
    }

    /**
     * Creates a default engagement list spanning 4 years when no engagements exist
     */
    private List<EngagementData> createDefaultEngagementList(User user) {
        final var now = Instant.now();
        final var twoYearsInSeconds = 2L * 365 * 24 * 60 * 60;

        final var defaultEngagement = new EngagementData(
                now.minusSeconds(twoYearsInSeconds),
                now.plusSeconds(twoYearsInSeconds),
                null,
                user.getUiBusinessUnit());

        return List.of(defaultEngagement);
    }

    /**
     * Expands engagement data by adding intermediate blocks for gaps and extending to present
     */
    private List<EngagementData> expandEngagementDataWithGaps(List<EngagementData> engagementData) {
        final var expandedData = addEngagementsWithIntermediateGaps(engagementData);
        return addFinalBlockIfNeeded(engagementData, expandedData);
    }

    /**
     * Returns a new list with engagements and intermediate gap blocks
     */
    private List<EngagementData> addEngagementsWithIntermediateGaps(List<EngagementData> engagementData) {
        return IntStream.range(0, engagementData.size())
                .boxed()
                .flatMap(i -> {
                    final var current = engagementData.get(i);
                    final var engagementStream = Stream.of(current);

                    if (hasNextEngagement(engagementData, i)) {
                        final var next = engagementData.get(i + 1);
                        final var intermediateStream = createIntermediateBlock(current, next).stream();
                        return Stream.concat(engagementStream, intermediateStream);
                    }

                    return engagementStream;
                })
                .toList();
    }

    /**
     * Creates an intermediate block between two engagements if there's a positive time gap
     */
    private Optional<EngagementData> createIntermediateBlock(EngagementData current, EngagementData next) {
        if (current.checkOut().isBefore(next.checkIn())) {
            return Optional.of(new EngagementData(
                    current.checkOut(),
                    next.checkIn(),
                    null,
                    current.uiBusinessUnit()
            ));
        }
        return Optional.empty();
    }

    /**
     * Returns a new list with a final block added if the last engagement is in the past
     */
    private List<EngagementData> addFinalBlockIfNeeded(List<EngagementData> engagementData,
                                                       List<EngagementData> expandedData) {
        final var lastEngagement = engagementData.get(engagementData.size() - 1);
        final var now = Instant.now();

        if (lastEngagement.checkOut().isBefore(now)) {
            final var finalBlock = new EngagementData(
                    lastEngagement.checkOut(),
                    now,
                    null,
                    lastEngagement.uiBusinessUnit()
            );

            return Stream.concat(expandedData.stream(), Stream.of(finalBlock))
                    .toList();
        }

        return expandedData;
    }

    /**
     * Checks if there's a next engagement in the list
     */
    private boolean hasNextEngagement(List<EngagementData> engagementData, int currentIndex) {
        return currentIndex < engagementData.size() - 1;
    }

    private record EngagementData(
            Instant checkIn,
            Instant checkOut,
            UUID uiShip,
            UUID uiBusinessUnit) {
    }
}
