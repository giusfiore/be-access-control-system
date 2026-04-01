package com.msccruises.host.app.acs.services.groups;

import com.msccruises.host.app.acs.entities.member.Member;
import com.msccruises.host.app.acs.services.users.dto.user.nested.MembershipDto;
import lombok.AllArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
@AllArgsConstructor
public class DefaultMemberService implements MemberService {
    private final MongoTemplate mongoTemplate;

    @Override
    public MultiValueMap<UUID, MembershipDto> getMembersGroups(Set<UUID> userIds) {
        final var query = Query.query(Criteria.where("userId").in(userIds));
        return mongoTemplate
                .find(query, Member.class)
                .stream()
                .map(member -> Map.entry(member.getUserId(), toDto(member)))
                .collect(LinkedMultiValueMap::new,
                        (map, entry) -> map.add(entry.getKey(), entry.getValue()),
                        LinkedMultiValueMap::addAll);
    }

    @Override
    public Collection<MembershipDto> getMembersGroups(UUID userId) {
        final var query = Query.query(Criteria.where("userId").is(userId));
        return mongoTemplate
                .find(query, Member.class)
                .stream()
                .map(this::toDto)
                .toList();
    }

    private MembershipDto toDto(Member member) {
        final var membershipDto = new MembershipDto();

        membershipDto.setUiGroup(member.getGroupId());
        membershipDto.setName(member.getGroupName());
        membershipDto.setFrom(member.getJoinDate());

        return membershipDto;
    }
}