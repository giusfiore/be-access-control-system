package com.msccruises.host.app.acs.config.client.pelago.staging;

import com.msccruises.host.app.acs.config.client.pelago.staging.dto.StagingResponse;
import com.msccruises.host.app.acs.config.client.pelago.staging.rto.PersonalInfoUpdateRto;
import com.msccruises.host.app.acs.services.engagement.dto.PersonalInfoUpdateResponseDto;
import com.msccruises.host.app.commons.error.ServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange
public interface StagingAreaProxy {

    Logger log = LoggerFactory.getLogger(StagingAreaProxy.class);

    @PostExchange(
            url = "/stage",
            contentType = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    StagingResponse<PersonalInfoUpdateResponseDto> stagePersonalInfoUpdateWrapped(
            @RequestPart("resource") PersonalInfoUpdateRto request
    );

    default PersonalInfoUpdateResponseDto stagePersonalInfoUpdate(PersonalInfoUpdateRto request) {

        log.info("Staging personal info update for employee {}", request.getUiEmployee());
        final var response = stagePersonalInfoUpdateWrapped(request);
        log.info("Staged personal info update for employee {}, traceId: {}", request.getUiEmployee(), response.getTraceId());
        if (response.getResult() == null || !response.isSuccess()) {
            throw new ServiceException("Error staging personal info update, traceId: " + response.getTraceId(),
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Unable to stage personal info update");
        }
        return response.getResult();
    }

}
