package com.jinjin.oauth2server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.jinjin.oauth2server.loggingFilter.CorsLoggingFilter;
import com.jinjin.oauth2server.loggingFilter.RequestLoggingFilter;
import com.jinjin.oauth2server.loggingFilter.SecurityContextLoggingFilter;

@Configuration
public class LoggingConfig {
    @Bean
    public SecurityContextLoggingFilter securityContextLoggingFilter() {
        return new SecurityContextLoggingFilter();
    }

    @Bean
    public RequestLoggingFilter requestLoggingFilter() {
        return new RequestLoggingFilter();
    }

    @Bean
    public CorsLoggingFilter corsLoggingFilter() {
        return new CorsLoggingFilter();
    }

}
