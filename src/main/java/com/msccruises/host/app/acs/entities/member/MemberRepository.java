package com.msccruises.host.app.acs.entities.member;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;

import java.util.List;
import java.util.UUID;

public interface MemberRepository extends MongoRepository<Member, UUID> {
    List<Member> findAllByGroupId(UUID groupId);

    void deleteAllByGroupIdAndUserIdIn(UUID groupId, List<UUID> userIds);

    @Query(value = "{ userId: ?0 }", fields = "{ groupId: 1 }")
    List<Member> findAllGroupIdsByUserId(UUID userId);

    @Query("{ groupId : ?0 }")
    @Update(update = "{ $set: { groupName: ?1 } }")
    void patchAllGroupName(UUID uiGroup, String name);
}