package com.msccruises.host.app.acs.services.groups;

import com.msccruises.host.app.acs.entities.groups.Group;
import com.msccruises.host.app.acs.entities.groups.GroupRepository;
import com.msccruises.host.app.acs.entities.member.Member;
import com.msccruises.host.app.acs.entities.member.MemberRepository;
import com.msccruises.host.app.acs.services.groups.dto.GroupDto;
import com.msccruises.host.app.acs.services.groups.dto.GroupIdentityDto;
import com.msccruises.host.app.acs.services.groups.mapper.GroupMapper;
import com.msccruises.host.app.acs.services.groups.rto.GroupRto;
import com.msccruises.host.app.acs.services.organization.OrganizationService;
import com.msccruises.host.app.acs.services.resources.ResourceService;
import com.msccruises.host.app.acs.services.scopes.ScopeService;
import com.msccruises.host.app.acs.services.users.UserService;
import com.msccruises.host.app.commons.error.ElementNotFoundException;
import com.msccruises.host.app.resource.server.AuthenticatedUserInfo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.msccruises.host.app.acs.utils.MongoUtils.formatStringForRegex;

@Slf4j
@Component
@AllArgsConstructor
public class DefaultGroupService implements GroupService {
    private final GroupRepository groupRepository;
    private final MemberRepository memberRepository;
    private final MongoTemplate mongoTemplate;
    private final GroupMapper groupMapper;

    private final ScopeService scopeService;
    private final OrganizationService organizationService;
    private final ResourceService resourceService;
    private final UserService userService;

    @NonNull
    private Group findOrThrow(UUID uiGroup) {
        return groupRepository.findById(uiGroup)
                .orElseThrow(() -> new ElementNotFoundException("Group not found: " + uiGroup));
    }

    @Override
    @Transactional
    public void create(GroupRto groupRto) {
        this.validate(groupRto);
        final var group = groupMapper.toEntity(
                groupRto,
                AuthenticatedUserInfo.getUiBusinessUnit());

        groupRepository.save(group);

        if (groupRto.getUsers() != null) {
            final var members = groupRto.getUsers().stream()
                    .map(userId -> new Member(group.getId(), userId, Instant.now(), group.getName()))
                    .collect(Collectors.toSet());
            memberRepository.saveAll(members);
        }
    }


    @Override
    @Transactional
    public void patch(UUID uiGroup, GroupRto groupRto) {
        this.validate(groupRto);
        var targetGroup = this.findOrThrow(uiGroup);

        boolean isNameUpdated = !targetGroup.getName().equals(groupRto.getName());

        groupMapper.patchEntity(targetGroup, groupRto);

        final var patchedGroup = groupRepository.save(targetGroup);

        if (groupRto.getUsers() != null) {
            final var existingMembers = memberRepository.findAllByGroupId(uiGroup)
                    .stream()
                    .map(Member::getUserId)
                    .collect(Collectors.toSet());

            final var newUserIds = new HashSet<>(groupRto.getUsers());
            final var toRemove = existingMembers.stream()
                    .filter(userId -> !newUserIds.contains(userId))
                    .collect(Collectors.toList());
            final var toAdd = newUserIds.stream()
                    .filter(userId -> !existingMembers.contains(userId))
                    .map(userId -> new Member(uiGroup, userId, Instant.now(), patchedGroup.getName()))
                    .collect(Collectors.toSet());

            memberRepository.deleteAllByGroupIdAndUserIdIn(uiGroup, toRemove);
            memberRepository.saveAll(toAdd);
        }

        // Update groupName in all members if the name was updated
        if (isNameUpdated)
            memberRepository.patchAllGroupName(uiGroup, patchedGroup.getName());
    }

    @Override
    @Transactional
    public void delete(UUID uiGroup) {
        final var group = findOrThrow(uiGroup);
        group.setDeleted(true);
        groupRepository.save(group);
    }

    @Override
    public Page<GroupDto> search(@Nullable List<UUID> uiGroup, @NonNull Boolean deleted, @Nullable String text, @NonNull PageRequest request) {
        final var textSearch = formatStringForRegex(text);

        final var query = new Query()
                .addCriteria(Criteria.where("uiBusinessUnit").is(AuthenticatedUserInfo.getUiBusinessUnit()))
                .addCriteria(Criteria.where("deleted").is(deleted));

        if (textSearch != null)
            query.addCriteria(new Criteria()
                    .orOperator(
                            Criteria.where("name").regex(textSearch, "i"),
                            Criteria.where("description").regex(textSearch, "i")));

        if (uiGroup != null)
            query.addCriteria(Criteria.where("_id").in(uiGroup));

        final var count = mongoTemplate.count(query, Group.class);
        query.with(request);
        final var content = mongoTemplate
                .find(query, Group.class)
                .stream()
                .map(group -> {
                    final var members = memberRepository.findAllByGroupId(group.getId());
                    return groupMapper.toDto(
                            group,
                            members,
                            scopeService.findOrThrow(group.getScopes()),
                            organizationService.findOrgScopeOrThrow(
                                    group.getOrganizationScope().getOrganizationLevel(),
                                    group.getOrganizationScope().getUiItem()),
                            resourceService.find(group.getResourceGrants()));
                })
                .toList();

        return new PageImpl<>(content, request, count);
    }

    @Override
    @Transactional
    public void removeMember(@NonNull UUID uiGroup, @NonNull Set<UUID> uiUsers) {
        this.findOrThrow(uiGroup);
        memberRepository.deleteAllByGroupIdAndUserIdIn(uiGroup, uiUsers.stream().toList());
    }

    @Override
    @Transactional
    public void addMember(@NonNull UUID uiGroup, @NonNull Set<UUID> uiUsers) {
        final var group = this.findOrThrow(uiGroup);

        final var existingMembers = memberRepository.findAllByGroupId(uiGroup)
                .stream()
                .map(Member::getUserId)
                .collect(Collectors.toSet());

        final var newMembers = uiUsers.stream()
                .filter(userId -> !existingMembers.contains(userId))
                .map(userId -> new Member(uiGroup, userId, Instant.now(), group.getName()))
                .collect(Collectors.toSet());

        memberRepository.saveAll(newMembers);
    }

    @Override
    public List<GroupIdentityDto> getAll() {
        return groupRepository
                .findAllNames(AuthenticatedUserInfo.getUiBusinessUnit())
                .stream()
                .map(groupMapper::toIdentityDto)
                .toList();
    }

    @Override
    @Transactional
    public void addUserToHostGroup(UUID uiBusinessUnit, UUID userId) {
        final var groups = groupRepository.findAllByHostIsTrueAndUiBusinessUnit(uiBusinessUnit);
        final var members = groups.stream()
                .map(group -> new Member(group.getId(), userId, Instant.now(), group.getName()))
                .collect(Collectors.toSet());
        memberRepository.saveAll(members);
    }

    @Override
    @Transactional
    public void removeUserFromHostGroup(UUID uiBusinessUnit, UUID userId) {
        final var groups = groupRepository.findAllByHostIsTrueAndUiBusinessUnit(uiBusinessUnit);
        groups.forEach(group -> memberRepository.deleteAllByGroupIdAndUserIdIn(group.getId(), List.of(userId)));
    }

    private void validate(GroupRto groupRto) {
        final var scopes = groupRto.getScopes();
        scopeService.findOrThrow(scopes);

        final var users = groupRto.getUsers();
        if (users != null)
            userService.getValidUserIds(users);

        groupRto.getResourceGrants()
                .forEach(grant -> resourceService.checkGrantsExistence(
                        grant.getUiResourceGroup(),
                        grant.getUiResource(),
                        grant.getGrants()));
    }
}