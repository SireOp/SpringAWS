package com.example.springaws;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.time.Clock;

@Configuration
public class AppConfig {

    //  Example of a simple bean using Java's Clock
    @Bean
    public Clock systemClock() {
        return Clock.systemUTC();
    }

    //  HTTP client bean for calling external APIs
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(java.time.Duration.ofSeconds(3))
                .setReadTimeout(java.time.Duration.ofSeconds(5))
                .build();
    }
}
