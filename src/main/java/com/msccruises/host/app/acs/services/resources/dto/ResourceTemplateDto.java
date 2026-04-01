package com.msccruises.host.app.acs.services.resources.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collection;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResourceTemplateDto {
    @Schema(description = "Name of the resource template", example = "Basic Template")
    private String templateName;

    @Schema(description = "Groups of resources associated with this template")
    private Collection<ResourceGroupDto> resourceGroups;
}
