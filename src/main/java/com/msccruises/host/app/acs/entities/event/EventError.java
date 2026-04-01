package com.msccruises.host.app.acs.entities.event;

import com.msccruises.host.app.acs.config.mongo.UuidIdentifiedEntity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Getter
@Setter
@Document
@NoArgsConstructor
public class EventError extends UuidIdentifiedEntity {
    private String partitionId;
    private String eventHubName;
    private String consumerGroup;
    private String fullyQualifiedNamespace;

    private String messageId;

    private Instant enqueuedTime;
    private Long offset;
    private Long sequenceNumber;
    private String partitionKey;
    private String correlationId;
    private String eventTraceParent;
    private String contentType;
    private String body;

    private String throwableMessage;
    private String throwableStackTrace;
    private String causeMessage;
}
