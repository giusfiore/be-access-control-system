package com.msccruises.host.app.acs.entities.user;

import com.msccruises.host.app.acs.entities.user.host.engagement.EngagementStatus;
import com.msccruises.host.app.acs.event.services.contract.SyncRepository;
import com.msccruises.host.app.resource.server.authentication.principal.PrincipalType;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;

import java.time.LocalDate;
import java.util.*;

public interface UserRepository extends MongoRepository<User, UUID>, SyncRepository<User> {
    @Query("""
            {
              "isActive": { "$eq": true },
              "isDeleted": { "$eq": false },
              "providerMapping": {
                "$elemMatch": {
                  "providerKey": ?0,
                  "externalId": ?1
                }
              }
            }""")
    Optional<User> findActiveByProviderAndExternalId(ProvidersKey providersKey, String externalId);

    @Query("""
            {
              "isActive": { "$eq": true },
              "isDeleted": { "$eq": false },
              "providerMapping": {
                "$elemMatch": {
                  "providerKey": ?0,
                  "subject": ?1
                }
              }
            }""")
    Optional<User> findActiveByProviderAndSubject(ProvidersKey providersKey, String externalId);

    @Query("""
            {
                "isActive": { "$eq": true },
                "isDeleted": { "$eq": false },
                "hostUserInfo.employeeId": { "$eq": ?0 }
            }""")
    Optional<User> findActiveByEmployeeId(Integer employeeId);

    @Query(value = """
            {
                "hostUserInfo.uiEmployee": { "$exists": true, "$ne": null }
            }
            """, fields = "{ _id: 1, \"hostUserInfo.uiEmployee\": 1 }")
    List<User> findAllHost();

    @Query(value = "{ 'hostUserInfo.uiEmployee': { '$exists': true } }",
            fields = """
                    {
                        'firstName': 1,
                        'lastName': 1,
                        'emails': 1,
                        'hostUserInfo.uiEmployee': 1,
                        'hostUserInfo.employeeId': 1,
                        'hostUserInfo.engagements': 1
                    }""")
    List<User> findAllApplicant();

    @Query(value = """
            {
                "_id": { "$in": ?0 },
                "hostUserInfo.uiEmployee": { "$exists": true }
            }""",
            fields = """
                    {
                        'firstName': 1,
                        'lastName': 1,
                        'emails': 1,
                        'hostUserInfo.uiEmployee': 1,
                        'hostUserInfo.employeeId': 1,
                        'hostUserInfo.engagements': 1
                    }""")
    List<User> findApplicantByUserId(Set<UUID> ids);

    @Query(value = """
            {
                "hostUserInfo.uiEmployee": { "$in": ?0 }
            }""",
            fields = """
                            {
                                'firstName': 1,
                                'lastName': 1,
                                'emails': 1,
                                'hostUserInfo.uiEmployee': 1,
                                'hostUserInfo.employeeId': 1,
                                'hostUserInfo.engagements': 1
            }""")
    List<User> findApplicantByUiEmployee(Collection<UUID> uiEmployees);

    /**
     * This method is used by event consumer in order to update the user.
     *
     * @param uiEmployee the uiEmployee of the host
     * @return the user if found
     */
    @Query("""
            {
                "hostUserInfo.uiEmployee": { "$eq": UUID("?0") }
            }""")
    Optional<User> findBySyncId(UUID uiEmployee);

    @Query("""
            {
                "hostUserInfo.employeeId": { "$eq": ?0 }
            }""")
    Optional<User> findByEmployeeId(Integer employeeId);

    @Query(value = "{ 'hostUserInfo.employeeId': { '$eq': ?0 }}",
            fields = """
            {
                '_id': 1,
                'providerMapping':  1,
                'hostUserInfo': 1}""")
    Optional<User> providerMappingByEmployeeId(Integer employeeId);

    @Query(value = """
            {
                $expr: {
                    $gt: [
                        {
                            $size: {
                                $filter: {
                                    input: "$providerMapping",
                                    as: "pm",
                                    cond: {
                                        $and: [
                                            { $ne: [ "$$pm.lastEntityChange", null ] },
                                            { $ne: [ "$$pm.deprecated", true ] },
                                            { $ne: [ "$$pm.lastEntityChange", "$$pm.lastEntityPropagation" ] }
                                        ]
                                    }
                                }
                            }
                        },
                        0
                    ]
                }
            }""",
            fields = """
            {
                '_id': 1,
                'providerMapping':  1,
                'hostUserInfo': 1}""")
    List<User> accountsToMonitor();

    @Modifying
    @Query("{ '_id': { '$eq': ?0 } }")
    @Update("{ '$set': { 'providerMapping': ?1 } }")
    void updateProviderMapping(UUID uiUser, Set<ProviderMapping> providerMappings);

    @Query(value = "{ '_id': { '$in': ?0 } }", fields = "{ '_id': 1}")
    List<User> findAllIdById(Set<UUID> uiUsers);

    @Query(value = "{}",
            fields = """
                    {
                        '_id': 1,
                        'hostUserInfo.employeeId': 1,
                    }""")
    List<User> findAllIds();

    @Query(value = "{ userType: ?0 }",
            fields = """
                    {
                        '_id': 1,
                        'hostUserInfo.employeeId': 1,
                    }""")
    List<User> findAllIdsByUserType(PrincipalType host);

    @Query(value = """
            {
                "hostUserInfo.employeeId": { "$in": ?0 }
            }""",
            fields = """
                    {
                        '_id': 1,
                        'hostUserInfo.uiEmployee': 1,
                        'hostUserInfo.employeeId': 1,
                    }""")
    List<User> findBaseInfoByEmployeeIds(Set<Integer> uiEmployees);

    @Query(value = """
    {
        "_id": ?0,
        "hostUserInfo.engagements": {
            "$elemMatch": {
                "contractUiFile": ?1
            }
        }
    }
            """, exists = true)
    boolean existsContractFile(UUID userId, UUID contractUiFile);

    @Query(value = """
    {
        "_id": ?0,
        "hostUserInfo.engagements": {
            "$elemMatch": {
                "disembarkationLetterUiFile": ?1
            }
        }
    }
            """, exists = true)
    boolean existsDisembarkationLetterFile(UUID userId, UUID disembarkationLetterUiFile);

    @Query(value = """
            {
              "isActive": { "$eq": true },
              "isDeleted": { "$eq": false },
              "hostUserInfo.engagements": {
                    "$elemMatch": {
                        "uiShip" : ?0,
                        "uiBusinessUnit" : ?1,
                        "status": ?2
                        "checkIn": { $lte: ?3 },
                        "checkOut": { $gte: ?4)
                    }
                },
                "hostUserInfo.uiEmployee": { "$exists": true }
            }""",
            fields = """
                    {
                        'firstName': 1,
                        'lastName': 1,
                        'emails': 1,
                        'hostUserInfo.uiEmployee': 1,
                        'hostUserInfo.employeeId': 1,
                        'hostUserInfo.engagements': 1
                    }""")
    List<User> findAllApplicantByUiShipAndEngagementStatus(UUID uiShip, UUID uiBusinessUnit, EngagementStatus engagementStatus, LocalDate start, LocalDate end);
}
