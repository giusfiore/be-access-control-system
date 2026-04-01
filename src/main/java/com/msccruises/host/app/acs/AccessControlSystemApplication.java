package com.msccruises.host.app.acs;

import com.msccruises.host.app.acs.services.account.impl.properties.PasswordResetProperties;
import com.msccruises.host.app.acs.services.users.location.properties.LocationProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableAsync
@EnableCaching
@EnableScheduling
@SpringBootApplication
@EnableConfigurationProperties({LocationProperties.class, PasswordResetProperties.class})
public class AccessControlSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(AccessControlSystemApplication.class, args);
    }
}
