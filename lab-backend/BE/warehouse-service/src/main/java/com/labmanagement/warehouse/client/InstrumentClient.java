package com.labmanagement.warehouse.client;

import com.labmanagement.warehouse.dto.ReagentResponseDTO;
import com.labmanagement.warehouse.dto.VendorResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;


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

        public WebClient getClient() {
        return webClient;
    }


}
