package com.labmanagement.patient.service;

import com.labmanagement.patient.dto.TestResultDetailDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import org.springframework.web.reactive.function.client.ClientResponse; // Import ClientResponse

import java.util.List;
import java.util.Collections;
import java.util.stream.Collectors; // Cần cho String.join

@Component
public class TestOrderServiceClient {

    private final WebClient webClient;

    public TestOrderServiceClient(WebClient.Builder webClientBuilder, 
                                @Value("${services.testorder-service.url}") String testOrderServiceUrl) {
        
        this.webClient = webClientBuilder
                .baseUrl(testOrderServiceUrl) 
                .build();
    }

    // Hàm xử lý lỗi 4xx (Giả định)
    private static Mono<? extends Throwable> handle4xxError(ClientResponse response) {
        return Mono.error(new WebClientResponseException(
            response.statusCode().value(),
            "TestOrder Service Client Error",
            response.headers().asHttpHeaders(),
            null, null
        ));
    }


    /**
     * Gọi API GET /api/test-results/batch
     * Lấy chi tiết của nhiều TestResult bằng danh sách IDs.
     */
    public List<TestResultDetailDTO> getTestResultsByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList(); 
        }

        // ✅ FIX: Không join chuỗi thủ công. 
        // Thay vào đó, chúng ta sẽ sử dụng khả năng mở rộng (expansion) của uriBuilder.
        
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
}