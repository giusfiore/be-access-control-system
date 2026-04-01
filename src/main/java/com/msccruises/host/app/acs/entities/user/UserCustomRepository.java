package com.msccruises.host.app.acs.entities.user;

import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import com.msccruises.host.app.resource.server.authentication.ClientType;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static com.msccruises.host.app.acs.utils.MongoUtils.formatStringForRegex;
import static org.springframework.data.mongodb.core.query.Criteria.where;

@Repository
@AllArgsConstructor
public class UserCustomRepository {
    private MongoTemplate mongoTemplate;

    public Page<User> search(@Nullable String text,
                             @Nullable Set<UUID> groups,
                             @Nullable Set<PrincipalType> userTypes,
                             @Nullable Set<UUID> ships,
                             @Nullable Set<UUID> uiDivisions,
                             @Nullable LocalDate currentDate,
                             @NonNull Pageable pageable,
                             @NonNull Set<ClientType> clientTypeSet,
                             @NonNull Instant loginInstant) {
        final var finalCriteria = getCriteria(
                List.of(
                        buildUiBusinessUnitCriteria(),
                        buildLoginCriteria(clientTypeSet, loginInstant),
                        buildTextSearchCriteria(text),
                        buildDivisionCriteria(uiDivisions),
                        buildGroupCriteria(groups),
                        buildCriteria(userTypes),
                        buildEngagementCriteria(ships, currentDate)));

        final var query = new Query(finalCriteria).with(pageable);

        final var users = mongoTemplate.find(query, User.class);

        return PageableExecutionUtils.getPage(
                users,
                pageable,
                () -> mongoTemplate.count(Query.of(query).limit(-1).skip(-1), User.class));
    }

    private Optional<Criteria> buildLoginCriteria(Set<ClientType> clientTypes, Instant searchInstant) {
        if (clientTypes == null || clientTypes.isEmpty()) {
            return Optional.empty();
        }

        if (clientTypes.size() == 1) {
            final var clientType = clientTypes.iterator().next();
            return Optional.of(Criteria
                    .where("providerMapping")
                    .elemMatch(getProviderMappingCriteria(clientType, searchInstant)));
        }

        final var criteriaList = clientTypes.stream()
                .map(clientType -> Criteria.where("providerMapping")
                        .elemMatch(getProviderMappingCriteria(clientType, searchInstant)))
                .toList();

        return Optional.of(new Criteria().orOperator(criteriaList.toArray(new Criteria[0])));
    }

    private Criteria getProviderMappingCriteria(ClientType clientType, Instant searchInstant) {
        if (clientType == ClientType.APP) {
            return getAccessCriteria(searchInstant, "lastAppLogin");
        } else if (clientType == ClientType.DASHBOARD) {
            return getAccessCriteria(searchInstant, "lastDashboardLogin");
        } else {
            throw new IllegalArgumentException("Unsupported client type: " + clientType);
        }
    }

    private static Criteria getAccessCriteria(Instant searchInstant, String lastAppLogin) {
        return searchInstant != null
                ? Criteria.where(lastAppLogin).gte(searchInstant)
                : Criteria.where(lastAppLogin).exists(true).ne(null);
    }


    private Optional<Criteria> buildUiBusinessUnitCriteria() {
        return Optional.of(new Criteria()
                .orOperator(
                        where("hostUserInfo.uiBusinessUnit").exists(false),
                        where("hostUserInfo.uiBusinessUnit").is(AuthenticatedUserInfo.getUiBusinessUnit())));
    }

    private Optional<Criteria> buildDivisionCriteria(Set<UUID> uiDivisions) {
        if (uiDivisions == null || uiDivisions.isEmpty())
            return Optional.empty();

        final var now = Instant.now();

        return Optional.of(where("hostUserInfo.engagements").elemMatch(
                where("checkIn").lte(now)
                        .and("checkOut").gte(now)
                        .and("position.uiDivision").in(uiDivisions)));
    }

    private Criteria getCriteria(List<Optional<Criteria>> criteria) {
        final var computedCriteria = criteria.stream()
                .flatMap(Optional::stream)
                .toList();

        if (computedCriteria.isEmpty())
            return new Criteria();

        return new Criteria().andOperator(computedCriteria.toArray(Criteria[]::new));
    }

    private Optional<Criteria> buildTextSearchCriteria(@Nullable String text) {
        if (!StringUtils.hasText(text))
            return Optional.empty();

        final var searchText = formatStringForRegex(text);
        if (searchText == null)
            return Optional.empty();

        if (text.matches("\\d+")) {
            return Optional.of(
                    new Criteria().orOperator(
                            where("fullNameSearchable").regex(searchText, "i"),
                            where("emails").elemMatch(where("email").regex(searchText, "i")),
                            where("hostUserInfo.employeeId").is(Integer.parseInt(text))));
        } else
            return Optional.of(
                    new Criteria().orOperator(
                            where("fullNameSearchable").regex(searchText, "i"),
                            where("emails").elemMatch(where("email").regex(searchText, "i"))));
    }

    private Optional<Criteria> buildGroupCriteria(Set<UUID> groups) {
        if (groups == null || groups.isEmpty())
            return Optional.empty();

        return Optional.of(where("isMemberOf").all(groups));
    }

    private <T> Optional<Criteria> buildCriteria(Set<T> values) {
        return Optional.ofNullable(values)
                .filter(v -> !v.isEmpty())
                .map(v -> where("userType").in(v));
    }

    private Optional<Criteria> buildEngagementCriteria(Set<UUID> ships, LocalDate currentDate) {
        return Optional.ofNullable(ships)
                .filter(s -> !s.isEmpty())
                .map(s -> where("hostUserInfo.engagements").elemMatch(
                        where("uiShip").in(s)
                                .and("checkIn").lte(currentDate)
                                .and("checkOut").gte(currentDate)));
    }
}

