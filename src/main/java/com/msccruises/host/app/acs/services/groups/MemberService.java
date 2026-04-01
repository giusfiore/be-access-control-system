package com.msccruises.host.app.acs.services.groups;

import com.msccruises.host.app.acs.services.users.dto.user.nested.MembershipDto;
import org.springframework.util.MultiValueMap;

import java.util.Collection;
import java.util.Set;
import java.util.UUID;

public interface MemberService {
    MultiValueMap<UUID, MembershipDto> getMembersGroups(Set<UUID> userIds);

    Collection<MembershipDto> getMembersGroups(UUID userId);
}
