package com.labmanagement.warehouse.client;

import lombok.extern.slf4j.Slf4j;


import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import com.labmanagement.warehouse.dto.UserOutputDTO;


/**
 * Client for communicating with the Iam Service via Eureka and WebClient.
 */
@Slf4j
@Component
public class IamClient {

    private static final String IAM_SERVICE_BASE_URL = "http://iam-service";
    private final WebClient webClient;

    public IamClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl(IAM_SERVICE_BASE_URL)
                .build();
    }

    public UserOutputDTO getUserById(String userId) {
        if (userId == null || userId.isEmpty()) {
            return null;
        }

        try {
            log.info("Fetching user details for userId: {} from IAM Service", userId);
            

            return this.webClient.get()
                    .uri("/api/users/{id}", userId)
                    .retrieve()
                    .bodyToMono(UserOutputDTO.class)
                    .block();
                    
        }  catch (WebClientResponseException.NotFound e) {
            log.warn("User not found in Iam Service: {}", userId);
            throw new RuntimeException("Reagent not found in Iam Service: " + userId);
        } catch (Exception e) {
            log.error("Error fetching reagent from Iam Service: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch reagent from Iam Service", e);
        }
    }
}
