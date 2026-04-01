package com.msccruises.host.app.acs.config.mongo.listener;

import com.msccruises.host.app.acs.entities.member.Member;
import com.msccruises.host.app.acs.entities.user.User;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.AfterDeleteEvent;
import org.springframework.data.mongodb.core.mapping.event.AfterSaveEvent;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Component;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Slf4j
@Component
@AllArgsConstructor
public class MongoMemberRedundancyHelper extends AbstractMongoEventListener<Member> {
    private final MongoTemplate mongoTemplate;

    private static @Nullable UUID getGroupId(Document deletionDocument) {
        try {
            return deletionDocument.get("groupId", UUID.class);
        } catch (Exception e) {
            log.error("Failed to get groupId from deletion document", e);
            return null;
        }
    }

    private static @Nullable List<UUID> getUserId(Document deletionDocument) {
        try {
            final var object = deletionDocument.get("userId", Document.class).get("$in");
            if (object == null) {
                log.error("UsersId $in query is null");
                return null;
            }

            if (object instanceof List<?> list)
                return list
                        .stream()
                        .filter(i -> i instanceof UUID)
                        .map(i -> (UUID) i)
                        .toList();
            else {
                log.error("UsersId $in query is not a list but {}", object.getClass());
                return null;
            }
        } catch (Exception e) {
            log.error("Failed to get userId from deletion document", e);
            return null;
        }
    }

    @Override
    public void onAfterDelete(AfterDeleteEvent<Member> event) {
        final var deletionDocument = event.getSource();
        final var groupId = getGroupId(deletionDocument);
        final var userId = getUserId(deletionDocument);
        if (groupId == null || userId == null)
            return;

        final var userToRemove = userId
                .stream()
                .map(UUID::toString)
                .collect(Collectors.joining(", "));
        log.info("Removing [{}] members from group {}", userToRemove, groupId);

        final var query = new Query(where("_id").in(userId));
        final var update = new Update().pull("isMemberOf", groupId);
        mongoTemplate.updateMulti(query, update, User.class);

        log.info("Removed {} members from group {}", userId.size(), groupId);
    }

    @Override
    public void onAfterSave(AfterSaveEvent<Member> event) {
        final var member = event.getSource();
        final var userId = member.getUserId();
        final var groupId = member.getGroupId();

        mongoTemplate.update(User.class)
                .matching(where("_id").is(userId))
                .apply(new Update().addToSet("isMemberOf", groupId))
                .first();
    }
}
