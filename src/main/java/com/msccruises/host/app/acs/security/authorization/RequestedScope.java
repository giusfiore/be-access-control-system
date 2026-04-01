package com.msccruises.host.app.acs.security.authorization;

import com.msccruises.host.app.acs.entities.scope.ScopeType;

import java.util.UUID;

public record RequestedScope(String name, UUID uiScope, ScopeType type, UUID uiImage, boolean isSelfShip) {
}
