package com.msccruises.host.app.acs.services.users.location;

import com.msccruises.host.app.acs.services.users.location.properties.LocationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class EmergencyNumberResolver {
    private final Map<UUID, String> emergencyNumbers = new ConcurrentHashMap<>(2);

    public EmergencyNumberResolver(LocationProperties properties) {
        properties.getEmergencyNumbers().forEach(this::putEntry);
    }

    private void putEntry(LocationProperties.EmergencyNumber emergencyNumber) {
        emergencyNumbers.put(emergencyNumber.getUiBusinessUnit(), emergencyNumber.getNumber());
    }

    public String getNumber(UUID uiBusinessUnit) {
        return emergencyNumbers.get(uiBusinessUnit);
    }
}
