package com.msccruises.host.app.acs.services.account.cache;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

public interface AccountVerificationRepository {

    Optional<AccountVerificationInfo> get(UUID uiUser);

    void save(UUID uiUser, AccountVerificationInfo accountVerificationInfo);

    void update(
            UUID uiUser,
            Function<AccountVerificationInfo, AccountVerificationInfo> mappingFunction);

    void updateOrCreate(
            UUID uiUser,
            Function<AccountVerificationInfo, AccountVerificationInfo> mappingFunction,
            Supplier<AccountVerificationInfo> defaultSupplier);

    void consumeToken(UUID uiUser);
}
