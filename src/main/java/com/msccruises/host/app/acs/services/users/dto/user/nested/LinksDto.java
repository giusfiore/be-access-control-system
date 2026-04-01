package com.msccruises.host.app.acs.services.users.dto.user.nested;

import com.azure.core.http.HttpMethod;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LinksDto {
    @Schema(description = "Provide the action that can be taken", example = "activate")
    private String action;

    @Schema(description = "Provide a label for the action that can be taken", example = "Activate")
    private String label;

    @Schema(description = "Provide the method to be used when taking the action")
    private HttpMethod method;

    @Schema(description = "Provide the url when this action can be taken")
    private String url;

    @Schema(description = "The number of milliseconds after the request can be considered in timout", example = "30000")
    private int timeout = 30000;

    public LinksDto(String action, String label, HttpMethod method, String url) {
        this.action = action;
        this.label = label;
        this.method = method;
        this.url = url;
    }
}
