package com.msccruises.host.app.acs.entities.userUpdate;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserUpdateRepository extends MongoRepository<UserUpdate, String> {

    List<UserUpdate> findByUiUserAndStatus(UUID uiUser, UserUpdateStatus status);

    List<UserUpdate> findByStatus(UserUpdateStatus status);

    Optional<UserUpdate> findByUiUserAndStatusOrderByCreatedAtDesc(UUID uiUser, UserUpdateStatus status);

    @Query("{ 'uiUser': ?0, 'status': { $in: ['PENDING', 'PELAGO_FAILED'] } }")
    List<UserUpdate> findPendingUpdatesByUser(UUID uiUser);

    boolean existsByUiUserAndStatus(UUID uiUser, UserUpdateStatus status);

    @Query("{ 'pelagoStagingId': ?0 }")
    Optional<UserUpdate> findByPelagoStagingId(UUID pelagoStagingId);
}