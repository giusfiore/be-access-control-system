package com.msccruises.host.app.acs.entities.member;

import com.msccruises.host.app.acs.config.mongo.UuidIdentifiedEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Member extends UuidIdentifiedEntity {
    private UUID groupId;
    private UUID userId;
    private Instant joinDate;
    private String groupName;


    public Member(UUID userId) {
        this.userId = userId;
        this.joinDate = Instant.now();
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof final Member member)) return false;

        return userId.equals(member.userId);
    }

    @Override
    public int hashCode() {
        return userId.hashCode();
    }
}
