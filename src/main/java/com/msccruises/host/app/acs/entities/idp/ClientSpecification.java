package com.msccruises.host.app.acs.entities.idp;

import com.msccruises.host.app.resource.server.authentication.ClientSource;
import com.msccruises.host.app.resource.server.authentication.ClientType;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ClientSpecification {
    WEB_APP(ClientType.APP, ClientSource.WEB_APP),
    APP(ClientType.APP, ClientSource.MOBILE_APP),
    DASHBOARD(ClientType.DASHBOARD, ClientSource.WEB_APP),
    MACHINE(ClientType.MACHINE, ClientSource.SERVICE);

    public final ClientType clientType;
    public final ClientSource clientSource;
}
