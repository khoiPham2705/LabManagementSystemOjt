package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.InstrumentResponseDTO;
import com.labmanagement.testorder.dto.ReagentDetailDTO;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Optional;

@Component
public class InstrumentServiceClient {


    private final WebClient warehouseClient;   //  8083
    private final WebClient instrumentClient;  //  8082

    public InstrumentServiceClient(WebClient.Builder webClientBuilder, 
                                   @Value("${services.warehouse-service.url}") String warehouseUrl,
                                   @Value("${services.instrument-service.url}") String instrumentUrl) {
        
   
        this.warehouseClient = webClientBuilder.clone().baseUrl(warehouseUrl).build();
        
     
        this.instrumentClient = webClientBuilder.clone().baseUrl(instrumentUrl).build();
    }

    /**
     * Tìm Máy 
     */
    public InstrumentResponseDTO findInstrumentByName(String name) {
        if (name == null || name.isBlank()) return null;
        final String searchKey = name.trim();
        
        try {
            InstrumentPageResponse response = this.warehouseClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/instruments")
                            .queryParam("search", searchKey)
                            .queryParam("page", 0)
                            .queryParam("size", 100)
                            .build())
                    .retrieve()
                    .bodyToMono(InstrumentPageResponse.class)
                    .block();

            if (response != null && response.getContent() != null) {
                return response.getContent().stream()
                        .filter(inst -> inst.getName() != null && inst.getName().trim().equalsIgnoreCase(searchKey))
                        .findFirst()
                        .orElse(null);
            }
        } catch (Exception e) {
            System.err.println("⚠️ Error calling Warehouse (8083) for instrument: " + name + ". " + e.getMessage());
        }
        return null;
    }

    /**
     * Tìm Máy theo ID 
     */
    public InstrumentResponseDTO getInstrumentById(String id) {
        if (id == null || id.isBlank()) return null;
        try {
            return this.warehouseClient.get()
                    .uri("/instruments/" + id) 
                    .retrieve()
                    .bodyToMono(InstrumentResponseDTO.class)
                    .block();
        } catch (Exception e) {
            System.err.println("⚠️ Error fetching instrument by ID from Warehouse: " + id);
            return null;
        }
    }

    /**
     * Tìm Thuốc Thử 
     */
    public ReagentDetailDTO getReagentById(String id) {
        try {
            // Sử dụng instrumentClient
            return this.instrumentClient.get()
                    .uri("/reagents/" + id) 
                    .retrieve()
                    .bodyToMono(ReagentDetailDTO.class)
                    .block();
        } catch (Exception e) {
            System.err.println("⚠️ Error fetching reagent details from InstrumentService (8082) for ID: " + id + ". " + e.getMessage());
            return null;
        }
    }


    @Data
    @NoArgsConstructor
    public static class InstrumentPageResponse {
        private List<InstrumentResponseDTO> content;
    }
}