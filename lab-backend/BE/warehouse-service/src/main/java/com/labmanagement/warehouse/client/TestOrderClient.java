package com.labmanagement.warehouse.client;


import com.labmanagement.warehouse.dto.*;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;


@Slf4j
@Component
public class TestOrderClient {
        private static final String TEST_ORDER_SERVICE_BASE_URL = "lb://test-order-service";
    private final WebClient webClient;

    public TestOrderClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl(TEST_ORDER_SERVICE_BASE_URL)
                .filter((request, next) -> {
                    var auth = SecurityContextHolder.getContext().getAuthentication();
                    if (auth != null && auth.getCredentials() instanceof String jwt) {
                        ClientRequest authenticatedRequest = ClientRequest.from(request)
                                .header("Authorization", "Bearer " + jwt)
                                .build();
                        return next.exchange(authenticatedRequest);
                    }
                    return next.exchange(request);
                })
                .build();

    }

        public TestResultResponseDTO getTestResultById(String testResultId) {
        try {
            log.info("Fetching test result details from Test order Service for ID: {}", testResultId);

            return webClient.get()
                    .uri("/test-results/{id}", testResultId)
                    .retrieve()
                    .bodyToMono(TestResultResponseDTO.class)
                    .block();

        } catch (WebClientResponseException.NotFound e) {
            log.warn("test result not found in Test order Service: {}", testResultId);
            throw new RuntimeException("test result not found in Test order service" + testResultId);
        } catch (Exception e) {
            log.error("Error fetching test result from Test Order Service: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch test result from Test order Service", e);
        }
    }

            public WebClient getClient() {
        return webClient;
    }
}
