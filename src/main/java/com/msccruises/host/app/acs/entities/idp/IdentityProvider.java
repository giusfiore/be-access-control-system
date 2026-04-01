package com.msccruises.host.app.acs.entities.idp;

import com.msccruises.host.app.acs.config.mongo.UuidIdentifiedEntity;
import com.msccruises.host.app.acs.entities.user.ProvidersKey;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

import java.net.URL;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Document
@NoArgsConstructor
@AllArgsConstructor
public class IdentityProvider extends UuidIdentifiedEntity {
    private ProvidersKey providerKey;

    private URL issuerLocationUri;

    private URL issuerUri;

    private UUID uiBusinessUnit;

    private String name;

    private String clientIdClaimKey;

    private String hostIdClaimKey;

    private String userIdClaimKey;

    private Map<String, ClientSpecification> knownClient;
}
