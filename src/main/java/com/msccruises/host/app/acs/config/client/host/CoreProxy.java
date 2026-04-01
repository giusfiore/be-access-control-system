package com.msccruises.host.app.acs.config.client.host;

import com.msccruises.host.app.commons.response.SingleItemResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.service.annotation.PostExchange;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public interface CoreProxy {
    @PostExchange(value = "/assets/{uuidAsset}",
            contentType = MediaType.MULTIPART_FORM_DATA_VALUE,
            accept = MediaType.APPLICATION_JSON_VALUE)
    void updateAsset(
            @PathVariable("uuidAsset") UUID uuidAsset,
            @RequestPart("image") MultipartFile image,
            @RequestParam AssetCluster cluster);

    @PostExchange(value = "/assets/{uuidAsset}", accept = MediaType.APPLICATION_JSON_VALUE)
    CompletableFuture<SingleItemResponse<AssetDto>> initializeUserPhoto(
            @PathVariable("uuidAsset") UUID uuidAsset,
            @RequestParam(name = "ui-employee") UUID uiEmployee,
            @RequestParam AssetCluster cluster);
}
