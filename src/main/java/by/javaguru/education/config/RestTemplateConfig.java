package by.javaguru.education.config;

import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class RestTemplateConfig {

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.requestFactory(
                        HttpComponentsClientHttpRequestFactory
                                ::new) // if we don't specify requestFactory it will take the default
                // java-http-client
                .build(); // which doesn't support PATCH-requests, so we use the Apache one
    }
}
