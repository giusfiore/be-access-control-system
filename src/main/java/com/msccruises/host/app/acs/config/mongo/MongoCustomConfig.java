package com.msccruises.host.app.acs.config.mongo;

import com.msccruises.host.app.acs.config.mongo.converter.DateToLocalDateConverter;
import com.msccruises.host.app.acs.config.mongo.converter.LocalDateToDateConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

import java.util.Arrays;

@Configuration
public class MongoCustomConfig {
    @Bean
    public MongoCustomConversions mongoCustomConversions() {
        return new MongoCustomConversions(
                Arrays.asList(
                        new LocalDateToDateConverter(),
                        new DateToLocalDateConverter()));
    }
}
