// package com.labmanagement.instrument.client;

// import com.fasterxml.jackson.databind.JsonNode;
// import com.labmanagement.instrument.dto.UserOutputDTO;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.stereotype.Component;
// import org.springframework.web.reactive.function.client.ClientRequest;
// import org.springframework.web.reactive.function.client.WebClient;
// import org.springframework.web.reactive.function.client.WebClientResponseException;

// @Slf4j
// @Component
// public class IamClient {

//     private static final String IAM_SERVICE_BASE_URL = "http://iam-service";
//     private final WebClient webClient;

//     public IamClient(WebClient.Builder webClientBuilder) {
//         this.webClient = webClientBuilder
//                 .baseUrl(IAM_SERVICE_BASE_URL)
//                 .filter((request, next) -> {
//                     var auth = SecurityContextHolder.getContext().getAuthentication();
//                     if (auth != null && auth.getCredentials() instanceof String jwt) {
//                         ClientRequest authenticatedRequest = ClientRequest.from(request)
//                                 .header("Authorization", "Bearer " + jwt)
//                                 .build();
//                         return next.exchange(authenticatedRequest);
//                     }
//                     return next.exchange(request);
//                 })
//                 .build();
//     }

//     public UserOutputDTO getUserById(String userId) {
//         if (userId == null || userId.isEmpty()) {
//             return null;
//         }

//         try {
//             log.info("Fetching user details for userId: {} from IAM Service", userId);

//             // IAM returns: { status, message, data: { id, fullName, email } }
//             JsonNode response = this.webClient.get()
//                     .uri("/api/users/{id}", userId)
//                     .retrieve()
//                     .bodyToMono(JsonNode.class)
//                     .block();

//             if (response != null && response.has("data")) {
//                 JsonNode data = response.get("data");
//                 return UserOutputDTO.builder()
//                         .id(data.path("id").asText(null))
//                         .fullName(data.path("fullName").asText(null))
//                         .email(data.path("email").asText(null))
//                         .build();
//             }

//             log.warn("No 'data' field found in IAM response for userId: {}", userId);
//             return null;

//         } catch (WebClientResponseException.NotFound e) {
//             log.warn("User not found in Iam Service: {}", userId);
//             return null;
//         } catch (Exception e) {
//             log.error("Error fetching user from Iam Service: {}", e.getMessage());
//             throw new RuntimeException("Failed to fetch user from Iam Service", e);
//         }
//     }
// }
