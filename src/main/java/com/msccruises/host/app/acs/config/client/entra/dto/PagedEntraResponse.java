package com.msccruises.host.app.acs.config.client.entra.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.net.URI;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PagedEntraResponse<T>{

    @JsonProperty("@odata.nextLink")
    private URI next;

    @JsonProperty("value")
    private List<T> result;
}
