package com.labmanagement.patient.service;

import com.labmanagement.patient.dto.ActiveOrderCheckDTO;
import com.labmanagement.patient.dto.TestResultDetailDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import org.springframework.web.reactive.function.client.ClientResponse; 

import java.util.List;
import java.util.Collections;
import java.util.stream.Collectors; 

@Component
public class TestOrderServiceClient {

    private final WebClient webClient;

    public TestOrderServiceClient(WebClient.Builder webClientBuilder, 
                                @Value("${services.testorder-service.url}") String testOrderServiceUrl) {
        
        this.webClient = webClientBuilder
                .baseUrl(testOrderServiceUrl) 
                .build();
    }

  
    private static Mono<? extends Throwable> handle4xxError(ClientResponse response) {
        return Mono.error(new WebClientResponseException(
            response.statusCode().value(),
            "TestOrder Service Client Error",
            response.headers().asHttpHeaders(),
            null, null
        ));
    }


    
    public List<TestResultDetailDTO> getTestResultsByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList(); 
        }

        
        try {
            List<TestResultDetailDTO> results = this.webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/test-results/batch")                    
                            .queryParam("ids", ids) 
                            .build())
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(), TestOrderServiceClient::handle4xxError)
                    .bodyToMono(new ParameterizedTypeReference<List<TestResultDetailDTO>>() {})
                    .block(); 

            return results != null ? results : Collections.emptyList();

        } catch (WebClientResponseException ex) {
            System.err.println("Error fetching test results batch: " + ex.getMessage());
            return Collections.emptyList(); 
        } catch (Exception e) {
            System.err.println("Error during getTestResultsByIds: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    public boolean hasActiveTestOrders(String medicalRecordCode) {
        if (medicalRecordCode == null || medicalRecordCode.isBlank()) {
            return false;
        }

        try {
            ActiveOrderCheckDTO response = this.webClient.get()
                    .uri(uriBuilder -> uriBuilder
                        .path("/test-orders/status/check-active")
                        .queryParam("mrCode", medicalRecordCode)
                        .build())
                    .retrieve()
                    .bodyToMono(ActiveOrderCheckDTO.class)
                    .block(); 

            return (response != null) && response.isHasActiveOrders();

        } catch (WebClientResponseException ex) {
            System.err.println("Error checking active test orders: " + ex.getMessage());
            return false;
        } catch (Exception e) {
            System.err.println("Error during hasActiveTestOrders: " + e.getMessage());
            return false;
        }
    }
}