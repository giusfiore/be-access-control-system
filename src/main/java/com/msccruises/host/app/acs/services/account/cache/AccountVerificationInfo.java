package com.msccruises.host.app.acs.services.account.cache;

import lombok.*;
import org.springframework.lang.NonNull;

import java.time.Instant;
import java.util.TreeSet;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountVerificationInfo {

    private Bucket verificationCodeBucket;

    private SlidingWindowLog birthDateSlidingWindow;

    private SlidingWindowLog genericSlidingWindow;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Bucket {
        private Integer verificationCode;
        private Instant expirationTime;
        private int tokens;

        public void consumeToken() {
            tokens--;
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SlidingWindowLog {
        private Instant exponentialDecay;

        @Getter(AccessLevel.NONE)
        private TreeSet<Instant> timestamps;

        @NonNull
        public TreeSet<Instant> getTimestamps() {
            if (timestamps == null)
                timestamps = new TreeSet<>();

            return timestamps;
        }
    }
}
