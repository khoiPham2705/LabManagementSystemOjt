package com.labmanagement.instrument.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

/**
 * WebClient configuration with JWT token forwarding for inter-service calls
 */
@Configuration
public class WebClientConfig {

    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder()
                .filter(jwtTokenForwardingFilter());
    }

    /**
     * Filter that automatically forwards JWT token from SecurityContext
     * to downstream service calls
     */
    private ExchangeFilterFunction jwtTokenForwardingFilter() {
        return ExchangeFilterFunction.ofRequestProcessor(clientRequest -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication != null && authentication.getCredentials() instanceof String) {
                String token = (String) authentication.getCredentials();
                
                ClientRequest newRequest = ClientRequest.from(clientRequest)
                        .header("Authorization", "Bearer " + token)
                        .build();
                
                return Mono.just(newRequest);
            }
            
            return Mono.just(clientRequest);
        });
    }
}
