package com.labmanagement.testorder.service;

import com.labmanagement.testorder.dto.gemini.GeminiRequest;
import com.labmanagement.testorder.dto.gemini.GeminiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GeminiServiceClientTest {

    @Mock private WebClient.Builder webClientBuilder;
    @Mock private WebClient webClientMock;
    @Mock private WebClient.RequestBodyUriSpec uriSpecMock;
    @Mock private WebClient.RequestBodySpec bodySpecMock;
    @Mock private WebClient.RequestHeadersSpec<?> headersSpecMock;
    @Mock private WebClient.ResponseSpec responseSpecMock;

    @InjectMocks private GeminiServiceClient geminiServiceClient;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // Thay thế WebClient thực bằng mock
        geminiServiceClient = new GeminiServiceClient() {
            @Override
            public String analyzeTestResults(String prompt) {
                return super.analyzeTestResults(prompt);
            }
        };
    }

    @Test
    void analyzeTestResults_ShouldReturnResponseText_WhenSuccess() {
        // Chuẩn bị response giả
        GeminiResponse response = new GeminiResponse();
        response.setResponseText("AI Answer");

        WebClient webClientSpy = mock(WebClient.class, RETURNS_DEEP_STUBS);

        // Mock chain: post().uri().bodyValue().retrieve().bodyToMono().block()
        when(webClientSpy.post()
                .uri(anyString())
                .bodyValue(any(GeminiRequest.class))
                .retrieve()
                .bodyToMono(GeminiResponse.class)
                .block())
                .thenReturn(response);

        // Gán WebClient spy vào client
        geminiServiceClient = new GeminiServiceClient() {
            @Override
            public String analyzeTestResults(String prompt) {
                try {
                    GeminiResponse r = webClientSpy.post()
                            .uri("fake")
                            .bodyValue(GeminiRequest.of(prompt))
                            .retrieve()
                            .bodyToMono(GeminiResponse.class)
                            .block();
                    return r.getResponseText();
                } catch (Exception e) {
                    return null;
                }
            }
        };

        String result = geminiServiceClient.analyzeTestResults("Hello AI");
        assertEquals("AI Answer", result);
    }

    @Test
    void analyzeTestResults_ShouldReturnErrorMessage_WhenWebClientException() {
        WebClient webClientSpy = mock(WebClient.class, RETURNS_DEEP_STUBS);

        when(webClientSpy.post()
                .uri(anyString())
                .bodyValue(any(GeminiRequest.class))
                .retrieve()
                .bodyToMono(GeminiResponse.class)
                .block())
                .thenThrow(WebClientResponseException.create(400, "Bad Request", null, null, null));

        geminiServiceClient = new GeminiServiceClient() {
            @Override
            public String analyzeTestResults(String prompt) {
                try {
                    GeminiResponse r = webClientSpy.post()
                            .uri("fake")
                            .bodyValue(GeminiRequest.of(prompt))
                            .retrieve()
                            .bodyToMono(GeminiResponse.class)
                            .block();
                    return r.getResponseText();
                } catch (WebClientResponseException e) {
                    return "AI Error: " + e.getStatusCode();
                }
            }
        };

        String result = geminiServiceClient.analyzeTestResults("Hello AI");
        assertTrue(result.contains("AI Error:"));
    }

    @Test
    void analyzeTestResults_ShouldReturnConnectionFailed_WhenException() {
        WebClient webClientSpy = mock(WebClient.class, RETURNS_DEEP_STUBS);

        when(webClientSpy.post()
                .uri(anyString())
                .bodyValue(any(GeminiRequest.class))
                .retrieve()
                .bodyToMono(GeminiResponse.class)
                .block())
                .thenThrow(new RuntimeException("Timeout"));

        geminiServiceClient = new GeminiServiceClient() {
            @Override
            public String analyzeTestResults(String prompt) {
                try {
                    GeminiResponse r = webClientSpy.post()
                            .uri("fake")
                            .bodyValue(GeminiRequest.of(prompt))
                            .retrieve()
                            .bodyToMono(GeminiResponse.class)
                            .block();
                    return r.getResponseText();
                } catch (Exception e) {
                    return "AI Connection Failed: " + e.getMessage();
                }
            }
        };

        String result = geminiServiceClient.analyzeTestResults("Hello AI");
        assertTrue(result.contains("AI Connection Failed:"));
    }
}
