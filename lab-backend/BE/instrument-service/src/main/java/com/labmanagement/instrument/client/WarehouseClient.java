package com.labmanagement.instrument.client;

import com.labmanagement.instrument.dto.*;
import lombok.extern.slf4j.Slf4j;

// import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;


@Slf4j
@Component
public class WarehouseClient {
            private static final String WAREHOUSE_SERVICE_BASE_URL = "http://warehouse-service";
    private final WebClient webClient;

    public WarehouseClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl(WAREHOUSE_SERVICE_BASE_URL)
                // // Filter to automatically forward the JWT token from the SecurityContext
                // .filter((request, next) -> {
                //     var auth = SecurityContextHolder.getContext().getAuthentication();
                //     if (auth != null && auth.getCredentials() instanceof String jwt) {
                //         ClientRequest authenticatedRequest = ClientRequest.from(request)
                //                 .header("Authorization", "Bearer " + jwt)
                //                 .build();
                //         return next.exchange(authenticatedRequest);
                //     }
                //     return next.exchange(request);
                // })
                .build();
    }
public InstrumentResponseDTO getInstrumentById(String id){
        try {
            log.info("Fetching instrument details from Warehouse Service for ID: {}", id);

            return webClient.get()
                    .uri("/instruments/{id}", id)
                    .retrieve()
                    .bodyToMono(InstrumentResponseDTO.class)
                    .block();

        } catch (WebClientResponseException.NotFound e) {
            log.warn("instrument not found in Warehouse Service: {}", id);
            throw new RuntimeException("instrument not found in Warehouse service" + id);
        } catch (Exception e) {
            log.error("Error fetching instrument from Warehouse Service: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch instrument from Warehouse Service", e);
        }
}

public UnitResponseDTO getUnitById(String id){
        try {
            log.info("Fetching unit details from Warehouse Service for ID: {}", id);

            return webClient.get()
                    .uri("/units/{id}", id)
                    .retrieve()
                    .bodyToMono(UnitResponseDTO.class)
                    .block();

        } catch (WebClientResponseException.NotFound e) {
            log.warn("unit not found in Warehouse Service: {}", id);
            throw new RuntimeException("unit not found in Warehouse service" + id);
        } catch (Exception e) {
            log.error("Error fetching unit from Warehouse Service: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch unit from Warehouse Service", e);
        }
}

            public WebClient getClient() {
        return webClient;
    }

}
