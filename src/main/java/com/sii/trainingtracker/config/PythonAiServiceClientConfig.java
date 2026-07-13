package com.sii.trainingtracker.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class PythonAiServiceClientConfig {

    @Bean
    @Qualifier("pythonAiServiceWebClient")
    public WebClient pythonAiServiceWebClient(@Value("${python-ai-service.base-url}") String baseUrl) {
        return WebClient.builder().baseUrl(baseUrl).build();
    }
}
