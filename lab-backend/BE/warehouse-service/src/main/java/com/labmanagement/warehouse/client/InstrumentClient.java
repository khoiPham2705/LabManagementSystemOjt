package com.labmanagement.warehouse.client;

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class InstrumentClient {

    private final WebClient webClient;
     // FIX: Use the Eureka registered service name as the base URL.
    // The @LoadBalanced WebClient will automatically resolve 'instrument-service' 
    // to a concrete IP:PORT by querying the Eureka Server.
    private static final String INSTRUMENT_SERVICE_NAME = "http://instrument-service/api";
    public InstrumentClient(WebClient.Builder webClientBuilder) {
        this.webClient = WebClient.builder()
                .baseUrl(INSTRUMENT_SERVICE_NAME)
                .build();
    }

    public WebClient getClient() {
        return webClient;
    }
}
