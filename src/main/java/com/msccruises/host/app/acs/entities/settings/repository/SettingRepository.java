package com.msccruises.host.app.acs.entities.settings.repository;

import com.msccruises.host.app.acs.entities.settings.entity.Setting;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SettingRepository extends MongoRepository<Setting, String> {
    Optional<Setting> findByKey(String key);

    @Query(value = """
            {
                key: { $ne: ?0 },
                group: ?1,
                groupOrder: ?2
            }
            """, count = true)
    int existsGroupDuplication(String key, String group, int groupOrder);
}
