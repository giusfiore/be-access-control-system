package com.msccruises.host.app.acs.security.provider.delegate.resolver.group;

import com.msccruises.host.app.acs.entities.groups.Group;
import com.msccruises.host.app.acs.entities.member.Member;
import com.msccruises.host.app.acs.entities.member.MemberRepository;
import com.msccruises.host.app.acs.entities.scope.ScopeRepository;
import com.msccruises.host.app.acs.security.authorization.RequestedScope;
import com.msccruises.host.app.resource.server.authentication.ClientType;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.lang.NonNull;
import org.springframework.security.access.AuthorizationServiceException;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class DefaultGroupResolver implements GroupResolver {
    private final MongoTemplate mongoTemplate;
    private final ConcurrentHashMap<UUID, Set<UUID>> allScopes;
    private final MemberRepository memberRepository;

    public DefaultGroupResolver(MongoTemplate mongoTemplate,
                                ScopeRepository scopeRepository, MemberRepository memberRepository) {
        this.mongoTemplate = mongoTemplate;
        this.memberRepository = memberRepository;
        this.allScopes = new ConcurrentHashMap<>();

        for (final var scope : scopeRepository.findAll()) {
            allScopes.computeIfAbsent(scope.getUiBusinessUnit(), key -> new HashSet<>())
                    .add(scope.getId());
        }
    }

    private static HashSet<UUID> getGroupScopeWithSelfShipScope(Group group, UUID uiSelfShipScope) {
        final var scopes = new HashSet<>(group.getScopes());
        scopes.add(uiSelfShipScope);
        return scopes;
    }

    private static Optional<Criteria> getScopeCriteria(@NonNull Set<UUID> scopes, boolean includeSelfShip) {
        final var criteria = new ArrayList<Criteria>();

        final var hasScope = !scopes.isEmpty();
        if (hasScope || includeSelfShip)
            criteria.add(where("grantOnAllScope").is(true));

        if (hasScope)
            criteria.add(where("scopes").in(scopes));

        if (includeSelfShip)
            criteria.add(where("grantOnSelfShipScope").is(true));

        if (criteria.isEmpty())
            return Optional.empty();
        else
            return Optional.of(new Criteria().orOperator(criteria));
    }

    private Set<UUID> getGroupScopes(Group group, UUID uiSelfShipScope) {
        if (group.isGrantOnAllScope())
            return getAllScope(group.getUiBusinessUnit());
        else if (group.isGrantOnSelfShipScope() && uiSelfShipScope != null)
            return getGroupScopeWithSelfShipScope(group, uiSelfShipScope);
        else
            return group.getScopes();
    }

    private Set<UUID> getAllScope(UUID uiBusinessUnit) {
        final var scopes = allScopes.get(uiBusinessUnit);

        if (scopes == null)
            throw new AuthorizationServiceException("No scopes found for business unit");

        return new HashSet<>(scopes);
    }

    private Set<String> getGrants(Group group, UUID requestedScopes) {
        return group
                .getResourceGrants()
                .stream()
                .filter(resourceGrant -> resourceGrant.getUiResource().equals(requestedScopes))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No grant found for requested resource"))
                .getGrants();
    }

    @Override
    public Collection<GroupInfo> resolve(
            @NonNull UUID uiBusinessUnit,
            @NonNull UUID userId,
            @NonNull UUID requestedResource,
            @NonNull Set<RequestedScope> requestedScopes,
            @NonNull ClientType clientType,
            @NonNull PrincipalType principalType) {
        final var scopes = new HashMap<UUID, RequestedScope>();
        UUID uiSelfShipScope = null;

        for (RequestedScope requestedScope : requestedScopes) {
            if (requestedScope.isSelfShip())
                uiSelfShipScope = requestedScope.uiScope();
            else
                scopes.put(requestedScope.uiScope(), requestedScope);
        }

        final var userGroups = findUserGroups(
                uiBusinessUnit,
                userId,
                requestedResource,
                scopes.keySet(),
                uiSelfShipScope != null, // this condition include self ship group if user has a ship
                clientType,
                principalType);

        if (userGroups.isEmpty())
            throw new AuthorizationServiceException("No user groups found");

        final var groupInfos = new ArrayList<GroupInfo>();
        for (Group group : userGroups) {
            final var organizationScope = group.getOrganizationScope();
            final var grantedScopes = getGroupScopes(group, uiSelfShipScope);
            final var grants = getGrants(group, requestedResource);

            groupInfos.add(
                    new GroupInfo(
                            organizationScope,
                            grantedScopes,
                            grants));
        }

        return groupInfos;
    }

    public List<Group> findUserGroups(@NonNull UUID uiBusinessUnit,
                                      @NonNull UUID userId,
                                      @NonNull UUID requestedResource,
                                      @NonNull Set<UUID> scopes,
                                      @NonNull boolean includeSelfShip,
                                      @NonNull ClientType clientType,
                                      @NonNull PrincipalType principalType) {
        final var criteria = new ArrayList<Criteria>();
        criteria.add(where("uiBusinessUnit").is(uiBusinessUnit));

        final boolean isHostBranch = ClientType.APP.equals(clientType) && PrincipalType.HOST.equals(principalType);

        if (isHostBranch) {
            // BRANCH 1: HOST = true
            criteria.add(where("host").is(true));
            criteria.add(where("deleted").is(false));
            criteria.add(where("resourceGrants").elemMatch(where("uiResource").is(requestedResource)));
        } else {
            // BRANCH 2: HOST = false con filtro su _id
            criteria.add(where("_id").in(getAllGroupIdsByUserId(userId)));
            criteria.add(where("host").is(false));
            criteria.add(where("deleted").is(false));
            criteria.add(where("resourceGrants").elemMatch(where("uiResource").is(requestedResource)));
        }

        getScopeCriteria(scopes, includeSelfShip).ifPresent(criteria::add);

        final var query = Query.query(new Criteria().andOperator(criteria));

        query.fields()
                .include("uiBusinessUnit")
                .include("grantOnAllScope")
                .include("grantOnSelfShipScope")
                .include("organizationScope")
                .include("resourceGrants")
                .include("scopes");

        query.with(Sort.by(Sort.Order.asc("name")));

        return mongoTemplate.find(query, Group.class);
    }

    private List<UUID> getAllGroupIdsByUserId(UUID userId) {
        return memberRepository
                .findAllGroupIdsByUserId(userId)
                .stream()
                .map(Member::getGroupId)
                .toList();
    }
}
