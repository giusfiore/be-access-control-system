package com.msccruises.host.app.acs.entities.settings.repository;

import com.msccruises.host.app.acs.entities.settings.entity.UserSetting;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserSettingRepository extends MongoRepository<UserSetting, UUID> {

    @Query("{ 'key' : ?0 }")
    List<UserSetting> findUserSettingForKey(String settingKey);

    @Query("{ 'uiUser' : ?0 }")
    List<UserSetting> findSettingForUser(UUID uiUser);

    @Query("{ 'uiUser' : ?0, 'key' : ?1 }")
    Optional<UserSetting> findByUserAndSettingKey(UUID uiUser, String settingKey);

    @Query("{ key : ?0 }")
    @Update(update = "{ $set: { label: ?1, validationRegex: ?2, group: ?3, groupOrder: ?4 } }")
    void patchAllUserSetting(String key,
                             String label,
                             String validationRegex,
                             String group,
                             int groupOrder);

    boolean existsByKeyAndUiUser(String key, UUID userId);
}
