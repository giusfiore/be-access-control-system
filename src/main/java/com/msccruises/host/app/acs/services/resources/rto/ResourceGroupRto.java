package com.msccruises.host.app.acs.services.resources.rto;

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
public class ResourceGroupRto {

    @NotBlank
    private String name;

    @NotBlank
    private String key;

    @NotNull
    private UUID id;

    private List<@Valid ResourceRto> resources;
}
