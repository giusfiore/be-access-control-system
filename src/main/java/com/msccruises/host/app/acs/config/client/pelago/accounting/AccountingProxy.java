package com.msccruises.host.app.acs.config.client.pelago.accounting;


import com.msccruises.host.app.acs.config.client.pelago.accounting.dto.FssResponseItemDto;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.PostExchange;

public interface AccountingProxy {

    @PostExchange("/contract-download/{uiFile}")
    FssResponseItemDto contractDownload(@PathVariable String uiFile);
}