package com.msccruises.host.app.acs.utils;

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@JacksonAnnotationsInside
@JsonSerialize(using = ConditionalInstantSerializer.class)
public @interface ConditionalDateFormat {
    /**
     * Field name that contains the boolean flag indicating if month/year only format should be used
     */
    String monthYearOnlyField();
}