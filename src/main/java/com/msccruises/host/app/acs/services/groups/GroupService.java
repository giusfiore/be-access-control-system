package com.msccruises.host.app.acs.services.groups;

import com.msccruises.host.app.acs.services.groups.dto.GroupDto;
import com.msccruises.host.app.acs.services.groups.dto.GroupIdentityDto;
import com.msccruises.host.app.acs.services.groups.rto.GroupRto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface GroupService {
    List<GroupIdentityDto> getAll();

    Page<GroupDto> search(@Nullable List<UUID> uiGroup, @NonNull Boolean deleted, @Nullable String text, @NonNull PageRequest request);

    void create(GroupRto groupRto);

    void patch(UUID uiGroup, GroupRto groupRto);

    void delete(UUID uiGroup);

    void addMember(UUID uiGroup, Set<UUID> uiUsers);

    void removeMember(UUID uiGroup, Set<UUID> uiUsers);

    void addUserToHostGroup(UUID uiBusinessUnit, UUID userId);

    void removeUserFromHostGroup(UUID uiBusinessUnit, UUID userId);
}
