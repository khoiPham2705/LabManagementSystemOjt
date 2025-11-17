package com.labmanagement.warehouse.client;

import com.labmanagement.warehouse.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
// import org.springframework.security.core.context.SecurityContextHolder; 
// import org.springframework.web.reactive.function.client.ClientRequest;


/**
 * Client for communicating with the Instrument Service via Eureka and WebClient.
 */
@Slf4j
@Component
public class InstrumentClient {

    private static final String INSTRUMENT_SERVICE_BASE_URL = "http://instrument-service";
    private final WebClient webClient;

    public InstrumentClient(WebClient.Builder webClientBuilder) {
this.webClient = webClientBuilder
                .baseUrl(INSTRUMENT_SERVICE_BASE_URL)
                // .filter((request, next) -> {
                //     var auth = SecurityContextHolder.getContext().getAuthentication();
                //     // Check if authenticated and if the credential is the JWT string
                //     if (auth != null && auth.getCredentials() instanceof String jwt) { 
                //         // Build a new request with the Authorization header
                //         ClientRequest authenticatedRequest = ClientRequest.from(request)
                //                 .header("Authorization", "Bearer " + jwt)
                //                 .build();
                //         return next.exchange(authenticatedRequest);
                //     }
                //     // If no token, proceed without the header
                //     return next.exchange(request);
                // })
                .build();
    }

    public ReagentResponseDTO getReagentById(String reagentId) {
        try {
            log.info("Fetching reagent details from Instrument Service for ID: {}", reagentId);

            return webClient.get()
                    .uri("/reagents/{id}", reagentId)
                    .retrieve()
                    .bodyToMono(ReagentResponseDTO.class)
                    .block();

        } catch (WebClientResponseException.NotFound e) {
            log.warn("Reagent not found in Instrument Service: {}", reagentId);
            throw new RuntimeException("Reagent not found in Instrument Service: " + reagentId);
        } catch (Exception e) {
            log.error("Error fetching reagent from Instrument Service: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch reagent from Instrument Service", e);
        }
    }

    public VendorResponseDTO getVendorById(String vendorId) {
        try {
            log.info("Fetching vendor details from Instrument Service for ID: {}", vendorId);

            return webClient.get()
                    .uri("/vendors/{id}", vendorId)
                    .retrieve()
                    .bodyToMono(VendorResponseDTO.class)
                    .block();

        } catch (WebClientResponseException.NotFound e) {
            log.warn("Vendor not found in Instrument Service for ID: {}", vendorId);
            throw new RuntimeException("Associated vendor not found in Instrument Service: " + vendorId);
        } catch (Exception e) {
            log.error("Error fetching vendor from Instrument Service: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch vendor from Instrument Service", e);
        }
    }

    public CatalogNumberResponseDTO getCatalogById(String catalogId) {
        try {
            log.info("Fetching catalog details from Instrument Service for ID: {}", catalogId);

            return webClient.get()
                    .uri("/catalogNumbers/{id}", catalogId)
                    .retrieve()
                    .bodyToMono(CatalogNumberResponseDTO.class)
                    .block();

        } catch (WebClientResponseException.NotFound e) {
            log.warn("Catalog not found in Instrument Service for ID: {}", catalogId);
            throw new RuntimeException("Associated catalog not found in Instrument Service: " + catalogId);
        } catch (Exception e) {
            log.error("Error fetching catalog from Instrument Service: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch catalog from Instrument Service", e);
        }
    }

        public LotNumberResponseDTO getLotById(String lotId) {
        try {
            log.info("Fetching lot details from Instrument Service for ID: {}", lotId);

            return webClient.get()
                    .uri("/lotNumbers/{id}", lotId)
                    .retrieve()
                    .bodyToMono(LotNumberResponseDTO.class)
                    .block();

        } catch (WebClientResponseException.NotFound e) {
            log.warn("Lot not found in Instrument Service for ID: {}", lotId);
            throw new RuntimeException("Associated lot not found in Instrument Service: " + lotId);
        } catch (Exception e) {
            log.error("Error fetching lot from Instrument Service: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch lot from Instrument Service", e);
        }
    }

            public ManufacturerResponseDTO getManufacturerById(String manufacturerId) {
        try {
            log.info("Fetching manufacturer details from Instrument Service for ID: {}", manufacturerId);

            return webClient.get()
                    .uri("/manufacturers/{id}", manufacturerId)
                    .retrieve()
                    .bodyToMono(ManufacturerResponseDTO.class)
                    .block();

        } catch (WebClientResponseException.NotFound e) {
            log.warn("Manufacturer not found in Instrument Service for ID: {}", manufacturerId);
            throw new RuntimeException("Associated manufacturer not found in Instrument Service: " + manufacturerId);
        } catch (Exception e) {
            log.error("Error fetching manufacturer from Instrument Service: {}", e.getMessage());
            throw new RuntimeException("Failed to fetch manufacturer from Instrument Service", e);
        }
    }


        public WebClient getClient() {
        return webClient;
    }


}
