package com.msccruises.host.app.acs.config.event;

import com.azure.messaging.eventhubs.EventProcessorClient;
import com.msccruises.host.app.acs.event.consumer.*;
import com.msccruises.hr.messaging.contract.accounting.CrewContractEventWrapper;
import com.msccruises.hr.messaging.contract.accounting.DisembarkationLetterEventWrapper;
import com.msccruises.hr.messaging.contract.contact.ContactInfoEventWrapper;
import com.msccruises.hr.messaging.contract.employee.EmployeeEventWrapper;
import com.msccruises.hr.messaging.contract.ipm.IpmEventWrapper;
import com.msccruises.hr.messaging.contract.scheduling.candidate.CandidateEventWrapper;
import com.msccruises.hr.messaging.contract.scheduling.resource.ResourceItemEventWrapper;
import com.msccruises.hr.messaging.engine.connection.contract.setting.LoadBalancingType;
import com.msccruises.hr.messaging.engine.processor.EventClientBuilderFactory;
import com.msccruises.hr.messaging.engine.processor.handler.EventProcessorBuilderFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "msc.hr.event.consumer", name = "enabled", havingValue = "true")
public class EventConsumerConfiguration {
    @Bean
    @ConditionalOnProperty(prefix = "enabled-consumers", name = "employee", havingValue = "true")
    public EventProcessorClient employeeEventConsumerClient(
            EmployeeEventConsumer consumer,
            EventClientBuilderFactory clientBuilderFactory,
            EventProcessorBuilderFactory processorBuilderFactory,
            @Value("${consumer-group}") String consumerGroup,
            @Value("${load-balancing-type}") LoadBalancingType loadBalancingType) {
        final var consumerBuilder = processorBuilderFactory
                .builder(EmployeeEventWrapper.class, consumer)
                .withEventInterestChecker(consumer);

        final var client = clientBuilderFactory
                .builder(EmployeeEventWrapper.class)
                .withConsumerGroup(consumerGroup)
                .withLoadBalancingStrategy(loadBalancingType)
                .withConsumer(consumerBuilder)
                .build()
                .buildEventProcessorClient();

        client.start();

        return client;
    }

    @Bean
    @ConditionalOnProperty(prefix = "enabled-consumers", name = "resource-item", havingValue = "true")
    public EventProcessorClient resourceItemEventConsumerClient(
            ResourceItemEventConsumer consumer,
            EventClientBuilderFactory clientBuilderFactory,
            EventProcessorBuilderFactory processorBuilderFactory,
            @Value("${consumer-group}") String consumerGroup,
            @Value("${load-balancing-type}") LoadBalancingType loadBalancingType) {
        final var consumerBuilder = processorBuilderFactory
                .builder(ResourceItemEventWrapper.class, consumer)
                .withEventInterestChecker(consumer);

        final var client = clientBuilderFactory
                .builder(ResourceItemEventWrapper.class)
                .withConsumerGroup(consumerGroup)
                .withLoadBalancingStrategy(loadBalancingType)
                .withConsumer(consumerBuilder)
                .build()
                .buildEventProcessorClient();

        client.start();

        return client;
    }

    @Bean
    @ConditionalOnProperty(prefix = "enabled-consumers", name = "candidate", havingValue = "true")
    public EventProcessorClient candidateEventConsumerClient(
            CandidateEventConsumer consumer,
            EventClientBuilderFactory clientBuilderFactory,
            EventProcessorBuilderFactory processorBuilderFactory,
            @Value("${consumer-group}") String consumerGroup,
            @Value("${load-balancing-type}") LoadBalancingType loadBalancingType) {
        final var consumerBuilder = processorBuilderFactory
                .builder(CandidateEventWrapper.class, consumer)
                .withEventInterestChecker(consumer);

        final var client = clientBuilderFactory
                .builder(CandidateEventWrapper.class)
                .withConsumerGroup(consumerGroup)
                .withLoadBalancingStrategy(loadBalancingType)
                .withConsumer(consumerBuilder)
                .build()
                .buildEventProcessorClient();

        client.start();

        return client;
    }

    @Bean
    @ConditionalOnProperty(prefix = "enabled-consumers", name = "contact-info", havingValue = "true")
    public EventProcessorClient contactInfoEventConsumerClient(
            ContactInfoEventConsumer consumer,
            EventClientBuilderFactory clientBuilderFactory,
            EventProcessorBuilderFactory processorBuilderFactory,
            @Value("${consumer-group}") String consumerGroup,
            @Value("${load-balancing-type}") LoadBalancingType loadBalancingType) {
        final var consumerBuilder = processorBuilderFactory
                .builder(ContactInfoEventWrapper.class, consumer)
                .withEventInterestChecker(consumer);

        final var client = clientBuilderFactory
                .builder(ContactInfoEventWrapper.class)
                .withConsumerGroup(consumerGroup)
                .withLoadBalancingStrategy(loadBalancingType)
                .withConsumer(consumerBuilder)
                .build()
                .buildEventProcessorClient();

        client.start();

        return client;
    }

    @Bean
    @ConditionalOnProperty(prefix = "enabled-consumers", name = "ipm", havingValue = "true")
    public EventProcessorClient ipmEventPropagationConsumerClient(
            IpmEventPropagationConsumer consumer,
            EventClientBuilderFactory clientBuilderFactory,
            EventProcessorBuilderFactory processorBuilderFactory,
            @Value("${consumer-group}") String consumerGroup,
            @Value("${load-balancing-type}") LoadBalancingType loadBalancingType) {
        final var consumerBuilder = processorBuilderFactory
                .builder(IpmEventWrapper.class, consumer)
                .withEventInterestChecker(consumer);

        final var client = clientBuilderFactory
                .builder(IpmEventWrapper.class)
                .withConsumerGroup(consumerGroup)
                .withLoadBalancingStrategy(loadBalancingType)
                .withConsumer(consumerBuilder)
                .build()
                .buildEventProcessorClient();

        client.start();

        return client;
    }

    @Bean
    @ConditionalOnProperty(prefix = "enabled-consumers", name = "crew-contract", havingValue = "true")
    public EventProcessorClient crewContractConsumerClient(
            CrewContractConsumer consumer,
            EventClientBuilderFactory clientBuilderFactory,
            EventProcessorBuilderFactory processorBuilderFactory,
            @Value("${consumer-group}") String consumerGroup,
            @Value("${load-balancing-type}") LoadBalancingType loadBalancingType) {
        final var consumerBuilder = processorBuilderFactory
                .builder(CrewContractEventWrapper.class, consumer)
                .withEventInterestChecker(consumer);

        final var client = clientBuilderFactory
                .builder(CrewContractEventWrapper.class)
                .withConsumerGroup(consumerGroup)
                .withLoadBalancingStrategy(loadBalancingType)
                .withConsumer(consumerBuilder)
                .build()
                .buildEventProcessorClient();

        client.start();

        return client;
    }

    @Bean
    @ConditionalOnProperty(prefix = "enabled-consumers", name = "disembarkation-letter", havingValue = "true")
    public EventProcessorClient disembarkationLetterConsumerClient(
            DisembarkationLetterConsumer consumer,
            EventClientBuilderFactory clientBuilderFactory,
            EventProcessorBuilderFactory processorBuilderFactory,
            @Value("${consumer-group}") String consumerGroup,
            @Value("${load-balancing-type}") LoadBalancingType loadBalancingType) {
        final var consumerBuilder = processorBuilderFactory
                .builder(DisembarkationLetterEventWrapper.class, consumer)
                .withEventInterestChecker(consumer);

        final var client = clientBuilderFactory
                .builder(DisembarkationLetterEventWrapper.class)
                .withConsumerGroup(consumerGroup)
                .withLoadBalancingStrategy(loadBalancingType)
                .withConsumer(consumerBuilder)
                .build()
                .buildEventProcessorClient();

        client.start();

        return client;
    }
}
