package com.labmanagement.instrument.client;

import com.labmanagement.instrument.dto.*;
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

        public TestOrderResponseDTO getTestOrderById(String testorderId) {
        try {
            log.info("Fetching test order details from Test order Service for ID: {}", testorderId);

            return webClient.get()
                    .uri("/test-orders/{id}", testorderId)
                    .retrieve()
                    .bodyToMono(TestOrderResponseDTO.class)
                    .block();

        } catch (WebClientResponseException.NotFound e) {
            log.warn("test order not found in Test order Service: {}", testorderId);
            throw new RuntimeException("test order not found in Test order service" + testorderId);
        } catch (Exception e) {
            log.error("Error fetching test order from Test Order Service: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch test order from Test order Service", e);
        }
    }

            public WebClient getClient() {
        return webClient;
    }
}
