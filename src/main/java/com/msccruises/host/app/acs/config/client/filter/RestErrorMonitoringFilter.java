package com.msccruises.host.app.acs.config.client.filter;

import com.msccruises.host.app.acs.config.client.filter.dto.RestError;
import com.msccruises.host.app.acs.config.client.filter.dto.RestErrorRequestInfo;
import com.msccruises.host.app.acs.config.client.filter.dto.RestErrorResponseInfo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.reactivestreams.Publisher;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Scope;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.reactive.ClientHttpRequest;
import org.springframework.http.client.reactive.ClientHttpRequestDecorator;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import reactor.core.publisher.Mono;

@Slf4j
@Scope("prototype")
@Component
@AllArgsConstructor
public class RestErrorMonitoringFilter implements ExchangeFilterFunction {
    private final ApplicationEventPublisher eventPublisher;
    private final WebExceptionMapper exceptionMappingFunction;
    private final ErrorTester errorTester;
    private final TraceIdSupplier traceIdSupplier;

    @Override
    public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {
        return next
                .exchange(request)
                .onErrorMap(error -> handleTransportError(request, error))
                .flatMap(response -> handleResponse(request, response));
    }

    private Throwable handleTransportError(ClientRequest request, Throwable throwable) {
        final var requestInfoError = mapRequestInfoError(request);
        final var error = getRestError(requestInfoError, new RestErrorResponseInfo(), throwable);
        emitEvent(error);
        return exceptionMappingFunction.map(error);
    }

    private Mono<ClientResponse> handleResponse(ClientRequest request, ClientResponse response) {
        if (errorTester.isError(response))
            return handleResponseError(request, response);

        return Mono.just(response);
    }

    private Mono<ClientResponse> handleResponseError(ClientRequest request, ClientResponse response) {
        final var requestInfoError = mapRequestInfoError(request);
        return response
                .bodyToMono(String.class)
                .defaultIfEmpty("missing")
                .flatMap(body -> buildError(
                        requestInfoError,
                        new RestErrorResponseInfo(
                                (HttpStatus) response.statusCode(),
                                body,
                                response.headers().asHttpHeaders()))
                        .doOnNext(this::emitEvent)
                        .flatMap(error -> Mono.error(exceptionMappingFunction.map(error))));
    }

    private Mono<? extends RestError> buildError(RestErrorRequestInfo requestInfoError,
                                                 RestErrorResponseInfo restErrorResponseInfo) {
        return Mono.just(
                getRestError(
                        requestInfoError,
                        restErrorResponseInfo,
                        null));
    }

    private RestError getRestError(RestErrorRequestInfo requestInfoError,
                                   RestErrorResponseInfo restErrorResponseInfo,
                                   @Nullable Throwable throwable) {
        return RestError.builder()
                .uri(requestInfoError.getUri())
                .requestHeaders(requestInfoError.getRequestHeaders())
                .requestBody(requestInfoError.getRequestBody())
                .errorCode(restErrorResponseInfo.getErrorCode())
                .responseHeaders(restErrorResponseInfo.getResponseHeaders())
                .responseBody(restErrorResponseInfo.getResponseBody())
                .throwable(throwable)
                .traceId(traceIdSupplier.getTraceId())
                .build();
    }

    private void emitEvent(RestError error) {
        try {
            eventPublisher.publishEvent(error);
        } catch (Exception e) {
            log.error("Failed to publish event", e);
        }
    }

    private RestErrorRequestInfo mapRequestInfoError(ClientRequest request) {
        final var body = (request.body() instanceof StateFullClientHttpRequestDecorator bodedRequest) ?
                bodedRequest.getStoredDataBuffer().toString()
                : "";
        return RestErrorRequestInfo
                .builder()
                .uri(request.url().toString())
                .requestHeaders(request.headers())
                .requestBody(body)
                .build();
    }

    @Getter
    private static class StateFullClientHttpRequestDecorator extends ClientHttpRequestDecorator {
        private DataBuffer storedDataBuffer;

        public StateFullClientHttpRequestDecorator(ClientHttpRequest delegate) {
            super(delegate);
        }

        @Override
        public Mono<Void> writeWith(Publisher<? extends DataBuffer> body) {
            return super.writeWith(
                    Mono
                            .from(body)
                            .doOnNext(dataBuffer -> storedDataBuffer = dataBuffer));
        }
    }
}
