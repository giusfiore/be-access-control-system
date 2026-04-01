package com.msccruises.host.app.acs.utils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;

import java.io.IOException;
import java.lang.reflect.Field;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import static java.time.format.DateTimeFormatter.ISO_INSTANT;

public class ConditionalInstantSerializer extends JsonSerializer<Instant> implements ContextualSerializer {

    private final DateTimeFormatter fullDateFormatter;
    private final DateTimeFormatter monthYearFormatter;
    private final String monthYearOnlyFieldName;

    public ConditionalInstantSerializer(String monthYearOnlyFieldName) {
        this.monthYearOnlyFieldName = monthYearOnlyFieldName;
        this.fullDateFormatter = DateTimeFormatter
                .ofPattern("dd/MM/yyyy", Locale.ENGLISH)
                .withZone(ZoneId.of("UTC"));
        this.monthYearFormatter = DateTimeFormatter
                .ofPattern("MM/yyyy", Locale.ENGLISH)
                .withZone(ZoneId.of("UTC"));
    }

    public ConditionalInstantSerializer() {
        this(null);
    }

    @Override
    public void serialize(Instant value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }

        boolean useMonthYearOnly = false;

        // Try to access the companion field that indicates month/year only formatting
        if (monthYearOnlyFieldName != null && serializers.getActiveView() == null) {
            Object currentValue = gen.currentValue();
            if (currentValue != null) {
                useMonthYearOnly = getBooleanFieldValue(currentValue, monthYearOnlyFieldName);
            }
        }

        gen.writeStartObject();
        gen.writeStringField("raw", ISO_INSTANT.format(value));

        if (useMonthYearOnly) {
            gen.writeStringField("formatted", monthYearFormatter.format(value));
        } else {
            gen.writeStringField("formatted", fullDateFormatter.format(value));
        }

        gen.writeEndObject();
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider prov, BeanProperty property) {
        if (property != null) {
            ConditionalDateFormat annotation = property.getAnnotation(ConditionalDateFormat.class);
            if (annotation != null) {
                return new ConditionalInstantSerializer(annotation.monthYearOnlyField());
            }

            // Fallback to TemporalPattern if present
            TemporalPattern tempPattern = property.getAnnotation(TemporalPattern.class);
            if (tempPattern != null) {
                // Return the original FormattedInstantSerializer for custom patterns
                return new FormattedInstantSerializer(
                        DateTimeFormatter
                                .ofPattern(tempPattern.pattern(), Locale.ENGLISH)
                                .withZone(ZoneId.of("UTC")));
            }
        }

        return new ConditionalInstantSerializer();
    }

    private boolean getBooleanFieldValue(Object obj, String fieldName) {
        try {
            Field field = findField(obj.getClass(), fieldName);
            if (field != null) {
                field.setAccessible(true);
                Object value = field.get(obj);
                return value instanceof Boolean ? (Boolean) value : false;
            }
        } catch (Exception e) {
            // Silently ignore reflection errors
        }
        return false;
    }

    private Field findField(Class<?> clazz, String fieldName) {
        Class<?> currentClass = clazz;
        while (currentClass != null) {
            try {
                return currentClass.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                currentClass = currentClass.getSuperclass();
            }
        }
        return null;
    }
}