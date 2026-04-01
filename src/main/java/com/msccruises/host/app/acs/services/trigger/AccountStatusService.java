package com.msccruises.host.app.acs.services.trigger;

import com.msccruises.host.app.acs.services.trigger.dto.HostAppIdentityStatusDto;

public interface AccountStatusService {
    HostAppIdentityStatusDto getStatus(Integer employeeId);
}
