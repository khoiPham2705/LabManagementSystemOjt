package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.gemini.GeminiRequest;
import com.labmanagement.testorder.dto.gemini.GeminiResponse;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class GeminiServiceClient {

    private final WebClient webClient;
    
    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.model:gemini-2.5-flash}")
    private String modelName;

    public GeminiServiceClient() {
        // 1. Cấu hình HttpClient có Timeout
        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, 10000) // Timeout =: 10s
                .responseTimeout(Duration.ofSeconds(10))             // Timeout wait for response: 10s
                .doOnConnected(conn -> 
                        conn.addHandlerLast(new ReadTimeoutHandler(10, TimeUnit.SECONDS))
                            .addHandlerLast(new WriteTimeoutHandler(10, TimeUnit.SECONDS)));

        // 2. Tạo WebClient với cấu hình trên
        this.webClient = WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    public String analyzeTestResults(String prompt) {
        try {

            String path = "/v1beta/models/" + modelName + ":generateContent";
            
            log.info("🚀 Sending request to Google: {}", path);

            GeminiResponse response = webClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("generativelanguage.googleapis.com")
                            .path(path)
                            .queryParam("key", apiKey.trim())
                            .build())
                    .bodyValue(GeminiRequest.of(prompt))
                    .retrieve()
                    .bodyToMono(GeminiResponse.class)
                    .block(); // Chờ tối đa 10s (theo config trên)

            if (response != null) {
                log.info("✅ AI Response received successfully!");
                return response.getResponseText();
            }
        } catch (WebClientResponseException e) {
            log.error("❌ Google API Error {}: {}", e.getStatusCode(), e.getResponseBodyAsString());
            return "AI Error: " + e.getStatusCode();
        } catch (Exception e) {
            log.error("❌ Connection Failed: {}", e.getMessage());
            return "AI Connection Failed: " + e.getMessage();
        }
        return "No response";
    }
}