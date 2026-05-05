package com.bedmaster.module.module_5.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    // RoutingService needs this to parse expressionJson from routing_rule table
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }
}