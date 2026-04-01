package com.msccruises.host.app.acs.config.client.iga.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginDto {

    private Claims claims;

    private Boolean passwordBase;

    private String moduleDisplay;

    private String sessionId;

    private String userName;

    private String profileUrl;


    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Claims {
        private String id;

        @JsonProperty("useruid")
        private String userUid;

        private String module;

        private String product;

        @JsonProperty("isadmin")
        private String isAdmin;

        private String app;
    }
}
