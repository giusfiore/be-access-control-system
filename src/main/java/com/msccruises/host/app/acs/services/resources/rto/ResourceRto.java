package com.msccruises.host.app.acs.services.resources.rto;

import com.msccruises.host.app.acs.entities.resource.ResourceType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResourceRto {

    @NotBlank
    private String name;

    @NotNull
    private UUID id;

    private ResourceType type;

    private String key;

    private List<String> grants;

    private List<@Valid TemplateRto> templates;
}
