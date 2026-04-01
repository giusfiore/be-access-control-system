package com.msccruises.host.app.acs.config.client.iga;

import com.msccruises.host.app.acs.config.client.iga.dto.ResetDto;
import com.msccruises.host.app.acs.config.client.iga.dto.UserInfoDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.PutExchange;

import java.util.List;
import java.util.UUID;

public interface IgaProxy {

    @GetExchange("api/entities/ADSAccount?EmployeeID={employeeId}&loadType=Slim&noUrls=true")
    List<UserInfoDto> getUser(
            @PathVariable("employeeId") Integer employeeId);

    default String getIgaIdByEmployeeId(Integer employeeId) {
        return getUser(employeeId)
                .stream()
                .findFirst()
                .map(UserInfoDto::getValues)
                .map(x -> x.get("UID_ADSAccount"))
                .orElse(null);
    }

    @PutExchange("/api/entity/ADSAccount/{adsAccount}/event/passwordReset")
    ResetDto resetPassword(@PathVariable("adsAccount") UUID adsAccount);
}
