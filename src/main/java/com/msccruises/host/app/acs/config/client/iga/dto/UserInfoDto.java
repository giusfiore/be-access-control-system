package com.msccruises.host.app.acs.config.client.iga.dto;

import lombok.*;
import org.springframework.lang.NonNull;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoDto {
    private int state;

    @Getter(AccessLevel.NONE)
    private Map<String, String> values;

    @NonNull
    public Map<String, String> getValues() {
        if(values == null)
            values = new HashMap<>();

        return values;
    }
}
