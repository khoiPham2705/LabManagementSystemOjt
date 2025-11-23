package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.InstrumentResponseDTO;
import com.labmanagement.testorder.dto.ReagentDetailDTO;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

@Component
public class InstrumentServiceClient {

    private final WebClient warehouseClient;   // 8083
    private final WebClient instrumentClient;  // 8082

    
    private static final String HARDCODED_TOKEN = "Bearer "; //token sau Bearer


    public InstrumentServiceClient(WebClient.Builder webClientBuilder, 
                                   @Value("${services.warehouse-service.url}") String warehouseUrl,
                                   @Value("${services.instrument-service.url}") String instrumentUrl) {
        this.warehouseClient = webClientBuilder.clone().baseUrl(warehouseUrl).build();
        this.instrumentClient = webClientBuilder.clone().baseUrl(instrumentUrl).build();
        
        System.out.println("✅ InstrumentClient: Using Hybrid Token Strategy (Relay + Hardcoded Fallback)");
    }

    
    private String getBestAvailableToken() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest request = attrs.getRequest();
                String authHeader = request.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    return authHeader; 
                }
            }
        } catch (Exception e) {
           
        }
        return HARDCODED_TOKEN; 
    }

    public InstrumentResponseDTO findInstrumentByName(String name) {
        if (name == null || name.isBlank()) return null;
        final String searchKey = name.trim();
        try {
            InstrumentPageResponse response = this.warehouseClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/instruments")
                            .queryParam("search", searchKey).queryParam("page", 0).queryParam("size", 100).build())
                    .header("Authorization", getBestAvailableToken()) 
                    .retrieve()
                    .bodyToMono(InstrumentPageResponse.class)
                    .block();

            if (response != null && response.getContent() != null) {
                return response.getContent().stream()
                        .filter(inst -> inst.getName() != null && inst.getName().trim().equalsIgnoreCase(searchKey))
                        .findFirst().orElse(null);
            }
        } catch (Exception e) {
            System.err.println("⚠️ Error calling Warehouse: " + e.getMessage());
        }
        return null;
    }

    public InstrumentResponseDTO getInstrumentById(String id) {
        if (id == null || id.isBlank()) return null;
        try {
            return this.warehouseClient.get()
                    .uri("/instruments/" + id)
                    .header("Authorization", getBestAvailableToken()) 
                    .retrieve()
                    .bodyToMono(InstrumentResponseDTO.class)
                    .block();
        } catch (Exception e) {
            System.err.println("⚠️ Error fetching instrument by ID: " + id + " | " + e.getMessage());
            return null;
        }
    }

    public ReagentDetailDTO getReagentById(String id) {
        try {
            return this.instrumentClient.get()
                    .uri("/reagents/" + id) 
                    .header("Authorization", getBestAvailableToken()) 
                    .retrieve()
                    .bodyToMono(ReagentDetailDTO.class)
                    .block();
        } catch (WebClientResponseException e) {
            System.err.println("❌ HTTP Error fetching Reagent " + id + ": " + e.getStatusCode());
            return null;
        } catch (Exception e) {
            System.err.println("❌ Connection Error fetching Reagent " + id + ": " + e.getMessage());
            return null;
        }
    }

    @Data
    @NoArgsConstructor
    public static class InstrumentPageResponse {
        private List<InstrumentResponseDTO> content;
    }
}