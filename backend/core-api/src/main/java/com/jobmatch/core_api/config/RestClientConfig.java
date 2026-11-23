package com.jobmatch.core_api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration 
public class RestClientConfig {
    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public RestClient aiRestClient(
            RestClient.Builder restClientBuilder,
            @Value("${ai.service.base-url:http://localhost:8000}") String baseUrl) {
        return restClientBuilder
                .baseUrl(baseUrl)
                .build();
    }
}
