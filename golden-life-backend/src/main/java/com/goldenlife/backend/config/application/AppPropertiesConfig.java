package com.goldenlife.backend.config.application;

import com.goldenlife.backend.common.constants.CommonConstants;
import com.goldenlife.backend.config.cors.CorsProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Shared application-level configuration properties and core infrastructure beans.
 */
@Configuration
@EnableConfigurationProperties(CorsProperties.class)
public class AppPropertiesConfig {

    @Bean
    public Clock applicationClock() {
        return Clock.system(ZoneId.of(CommonConstants.DEFAULT_TIMEZONE));
    }
}
