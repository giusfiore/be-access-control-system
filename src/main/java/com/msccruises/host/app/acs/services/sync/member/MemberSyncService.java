package com.msccruises.host.app.acs.services.sync.member;

import com.msccruises.host.app.acs.entities.member.Member;
import com.msccruises.host.app.acs.entities.member.MemberRepository;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.utils.LoggingUtils;
import lombok.AllArgsConstructor;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Component
@AllArgsConstructor
public class MemberSyncService {
    private static final String MEMBER_SYNC = "Member Sync";
    private final MemberRepository memberRepository;
    private final MongoTemplate mongoTemplate;

    @Async
    public void syncMembers() {
        LoggingUtils.logRetrievingAsset(MEMBER_SYNC);

        final var membership = memberRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        Member::getUserId,
                        Collectors.mapping(Member::getGroupId, Collectors.toSet())
                ));

        LoggingUtils.logAssetRetrieved(MEMBER_SYNC, membership.size());

        LoggingUtils.logFirstStage(MEMBER_SYNC);

        int i = 0;
        final var total = membership.size();
        for (final var member : membership.entrySet()) {
            final var userId = member.getKey();
            final var groups = member.getValue();
            if (groups.isEmpty())
                continue;

            final var query = new Query(where("_id").is(userId));
            final var update = new Update().set("isMemberOf", groups);

            mongoTemplate.updateFirst(query, update, User.class);
            i++;
            LoggingUtils.logStage(MEMBER_SYNC, i, total);
        }

        LoggingUtils.logLastStage(MEMBER_SYNC);
    }
}
