package com.msccruises.host.app.acs.config.client;

import com.msccruises.host.app.acs.config.client.filter.RestErrorMonitoringFilter;
import com.msccruises.host.app.acs.config.client.filter.dto.RestError;
import com.msccruises.host.app.acs.config.client.host.CoreProxy;
import com.msccruises.host.app.acs.config.client.iga.IgaProxy;
import com.msccruises.host.app.acs.config.client.pelago.accounting.AccountingProxy;
import com.msccruises.host.app.acs.config.client.pelago.commons.CommonsProxy;
import com.msccruises.host.app.acs.config.client.pelago.crew.CrewProxy;
import com.msccruises.host.app.acs.config.client.pelago.processor.ProcessorProxy;
import com.msccruises.host.app.acs.config.client.pelago.scheduling.SchedulingProxy;
import com.msccruises.host.app.acs.config.client.pelago.ship_itinerary.ShipItineraryProxy;
import com.msccruises.host.app.acs.config.client.pelago.skill.SkillProxy;
import com.msccruises.host.app.acs.config.client.pelago.staging.StagingAreaProxy;
import com.msccruises.host.app.acs.config.client.pelago.travel.TravelProxy;
import com.msccruises.host.app.commons.error.ProxyException;
import com.msccruises.host.app.commons.utils.TracingUtils;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;


@Configuration
public class HostAppClientConfig {

    private static boolean isErrorResponse(ClientResponse response) {
        return response.statusCode().isError();
    }

    private static ProxyException getProxyException(RestError restError) {
        return new ProxyException(
                "Cannot complete the request: " + restError,
                restError.getErrorCode(),
                restError.getUri(),
                "The system cannot comunicate with other needed system");
    }

    @Bean
    public RestErrorMonitoringFilter restErrorMonitoringFilter(
            ApplicationEventPublisher eventPublisher) {
        return new RestErrorMonitoringFilter(
                eventPublisher,
                HostAppClientConfig::getProxyException,
                HostAppClientConfig::isErrorResponse,
                TracingUtils::getTraceId);
    }

    @Bean
    public CoreProxy coreProxy(@Qualifier("hostAppAdminClient") WebClient webClient,
                               @Value("${GATEWAY_URL}") String hostAppGateway,
                               ApplicationEventPublisher eventPublisher) {
        return getGenericProxy(webClient, hostAppGateway, CoreProxy.class, eventPublisher);
    }

    @Bean
    public SkillProxy skillProxy(@Qualifier("pelagoClient") WebClient webClient,
                                 @Value("${url.pelago.skill}") String url,
                                 ApplicationEventPublisher eventPublisher) {
        return getGenericProxy(webClient, url, SkillProxy.class, eventPublisher);
    }

    @Bean
    public CommonsProxy commonsProxy(@Qualifier("pelagoClient") WebClient webClient,
                                     @Value("${url.pelago.commons}") String url,
                                     ApplicationEventPublisher eventPublisher) {
        return getGenericProxy(webClient, url, CommonsProxy.class, eventPublisher);
    }

    @Bean
    public CrewProxy crewProxy(@Qualifier("pelagoClient") WebClient webClient,
                               @Value("${url.pelago.crew}") String url,
                               ApplicationEventPublisher eventPublisher) {
        return getGenericProxy(webClient, url, CrewProxy.class, eventPublisher);
    }

    @Bean
    public StagingAreaProxy stagingAreaProxy(@Qualifier("pelagoClient") WebClient webClient,
                                             @Value("${url.pelago.staging-area}") String url,
                                             ApplicationEventPublisher eventPublisher) {
        return getGenericProxy(webClient, url, StagingAreaProxy.class, eventPublisher);
    }

    @Bean
    public SchedulingProxy schedulingProxy(@Qualifier("pelagoClient") WebClient webClient,
                               @Value("${url.pelago.scheduling}") String url,
                               ApplicationEventPublisher eventPublisher) {
        return getGenericProxy(webClient, url, SchedulingProxy.class, eventPublisher);
    }

    @Bean
    public ShipItineraryProxy shipItineraryProxy(@Qualifier("pelagoClient") WebClient webClient,
                                                 @Value("${url.pelago.ship-itinerary}") String url,
                                                 ApplicationEventPublisher eventPublisher) {
        return getGenericProxy(webClient, url, ShipItineraryProxy.class, eventPublisher);
    }

    @Bean
    public TravelProxy travelProxy(@Qualifier("pelagoClient") WebClient webClient,
                                   @Value("${url.pelago.travel}") String url,
                                   ApplicationEventPublisher eventPublisher) {
        return getGenericProxy(webClient, url, TravelProxy.class, eventPublisher);
    }

    @Bean
    public ProcessorProxy processorProxy(@Qualifier("pelagoClient") WebClient webClient,
                                         @Value("${url.pelago.processor}") String url,
                                         ApplicationEventPublisher eventPublisher) {
        return getGenericProxy(webClient, url, ProcessorProxy.class, eventPublisher);
    }

    @Bean
    public IgaProxy igaProxy(@Qualifier("igaClient") WebClient webClient,
                             @Value("${IGA_BASE_URL}") String url,
                             ApplicationEventPublisher eventPublisher) {
        return getGenericProxy(webClient, url, IgaProxy.class, eventPublisher);
    }

    @Bean
    public AccountingProxy accountingProxy(@Qualifier("pelagoClient") WebClient webClient,
                                           @Value("${url.pelago.accounting}") String url,
                                           ApplicationEventPublisher eventPublisher) {
        return getGenericProxy(webClient, url, AccountingProxy.class, eventPublisher);
    }

    private <T> T getGenericProxy(WebClient webClient, String hostAppGateway, Class<T> proxyType, ApplicationEventPublisher eventPublisher) {
        final var restErrorMonitoringFilter = new RestErrorMonitoringFilter(
                eventPublisher,
                HostAppClientConfig::getProxyException,
                HostAppClientConfig::isErrorResponse,
                TracingUtils::getTraceId);

        final var webClientCustom = webClient
                .mutate()
                .baseUrl(hostAppGateway)
                .filters(filters -> filters.add(restErrorMonitoringFilter))
                .build();

        final var httpServiceProxyFactory = HttpServiceProxyFactory
                .builderFor(WebClientAdapter.create(webClientCustom))
                .build();

        return httpServiceProxyFactory
                .createClient(proxyType);
    }
}
