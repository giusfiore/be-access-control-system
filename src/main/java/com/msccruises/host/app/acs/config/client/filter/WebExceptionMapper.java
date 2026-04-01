package com.msccruises.host.app.acs.config.client.filter;

import com.msccruises.host.app.acs.config.client.filter.dto.RestError;

public interface WebExceptionMapper {
    Throwable map(RestError restError);
}
