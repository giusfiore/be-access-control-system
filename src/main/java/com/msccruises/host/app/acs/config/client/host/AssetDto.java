package com.msccruises.host.app.acs.config.client.host;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class AssetDto {
    @Schema(description = "the id of the asset",
            example = "64b01576-2053-4eb4-b0e4-f28220e2dc6b")
    private UUID id;

    @Schema(description = "The content type of the asset",
            example = "image/png")
    private String contentType;
}
