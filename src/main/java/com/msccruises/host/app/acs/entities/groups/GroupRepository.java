package com.msccruises.host.app.acs.entities.groups;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.UUID;

public interface GroupRepository extends MongoRepository<Group, UUID> {
    List<Group> findAllByAdminIsTrueAndDeletedIsFalse();

    @Query(value = """
            { $and:
                [
                    { '_id':  { $in: ?0 }},
                    { 'deleted':  false },
                    { 'uiBusinessUnit': UUID(?1) },
                    { 'host': ?2 }
                ]
            }""")
    List<Group> findAllByUser(List<UUID> groupId, UUID uiBusinessUnit, boolean hostGroup);

    @Query(value = """
            { $and:
                [
                    { 'uiBusinessUnit': UUID(?0) },
                    { 'deleted': false },
                ]
            }""", fields = "{ 'name': 1, 'description': 1, 'uiBusinessUnit': 1 }")
    List<Group> findAllNames(UUID uiBusinessUnit);

    List<Group> findAllByHostIsTrueAndUiBusinessUnit(UUID uiBusinessUnit);
}
