package com.labmanagement.warehouse.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class InstrumentClient {

    private final WebClient webClient;

    public InstrumentClient(
            @Value("${instrument.service.url:http://localhost:8082/api}") String baseUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();
    }

    public WebClient getClient() {
        return webClient;
    }
}
