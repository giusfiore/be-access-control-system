package com.msccruises.host.app.acs.job.writer;

import com.msccruises.host.app.acs.entities.user.ProviderMapping;
import com.msccruises.host.app.acs.entities.user.User;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.item.Chunk;
import org.springframework.batch.item.ItemWriter;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.data.util.Pair;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.stream.Collectors;

import static org.springframework.data.mongodb.core.BulkOperations.BulkMode.UNORDERED;
import static org.springframework.data.mongodb.core.query.Criteria.where;

@Slf4j
@Component
@AllArgsConstructor
public class MongoItemWriter implements ItemWriter<User> {

    private final MongoTemplate mongoTemplate;

    @Override
    public void write(@NonNull Chunk<? extends User> chunk) {
        final var bulkUpdates = chunk
                .getItems()
                .stream()
                .map(this::updateOp)
                .toList();

        if (bulkUpdates.isEmpty()) {
            return;
        }

        mongoTemplate
                .bulkOps(UNORDERED, User.class)
                .upsert(bulkUpdates)
                .execute();
    }

    private Pair<Query, Update> updateOp(User user) {
        final var query = new Query(
                where("_id").is(user.getId()));

        final var cleanedProviderMapping = user.getProviderMapping()
                .stream()
                .filter(providerMapping -> clean(user.getId(), providerMapping))
                .collect(Collectors.toSet());
        final var update = new Update()
                .set("providerMapping", cleanedProviderMapping);

        return Pair.of(query, update);
    }

    private boolean clean(UUID id, ProviderMapping providerMapping) {
        if (providerMapping != null)
            return true;

        log.warn("Provider mapping null found for user with id: {}", id);
        return false;
    }
}
