package com.msccruises.host.app.acs.security.authorization;

import org.springframework.lang.NonNull;

import java.util.UUID;

public record MockingOwner(@NonNull UUID uiOwner, @NonNull String mockedUntil, @NonNull String fullName) {
}
