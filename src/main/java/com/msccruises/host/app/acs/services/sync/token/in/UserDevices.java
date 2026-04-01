package com.msccruises.host.app.acs.services.sync.token.in;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "UserDevices")
public class UserDevices {
    private Integer employeeId;
    private List<UserDeviceToken> devicesToken;
}
