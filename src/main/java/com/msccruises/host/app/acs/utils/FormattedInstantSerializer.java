package com.msccruises.host.app.acs.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static java.time.format.DateTimeFormatter.ISO_INSTANT;

public class FormattedInstantSerializer
        extends JsonSerializer<Instant>
        implements ContextualSerializer {

    private final DateTimeFormatter prettyFormatter;

    public FormattedInstantSerializer(DateTimeFormatter prettyFormatter) {
        this.prettyFormatter = prettyFormatter;
    }

    public FormattedInstantSerializer() {
        this(DateTimeFormatter
                .ofPattern("dd/MM/yyyy", Locale.ENGLISH)
                .withZone(ZoneId.of("UTC")));
    }

    @Override
    public void serialize(Instant value,
                          JsonGenerator gen,
                          SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }

        gen.writeStartObject();
        gen.writeStringField("raw", ISO_INSTANT.format(value));
        gen.writeStringField("formatted", prettyFormatter.format(value));
        gen.writeEndObject();
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov,
                                              BeanProperty property) {
        final var ann = property.getAnnotation(TemporalPattern.class);
        if (ann == null)
            return new FormattedInstantSerializer();

        return new FormattedInstantSerializer(
                DateTimeFormatter
                        .ofPattern(ann.pattern(), Locale.ENGLISH)
                        .withZone(ZoneId.of("UTC")));
    }
}
