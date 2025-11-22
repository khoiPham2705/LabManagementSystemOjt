package com.labmanagement.testorder.client; 

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class PatientClient {

    private final WebClient webClient;
    
  
    private static final String PATIENT_SERVICE_NAME = "lb://patient-service"; 

    public PatientClient(WebClient.Builder webClientBuilder) {
       
        this.webClient = webClientBuilder
                .baseUrl(PATIENT_SERVICE_NAME) 
                                .filter((request, next) -> {
                    var auth = SecurityContextHolder.getContext().getAuthentication();
                    if (auth != null && auth.getCredentials() instanceof String jwt) {
                        ClientRequest authenticatedRequest = ClientRequest.from(request)
                                .header("Authorization", "Bearer " + jwt)
                                .build();
                        return next.exchange(authenticatedRequest);
                    }
                    return next.exchange(request);
                })
                .build();
    }

    
    public WebClient getClient() {
        return webClient;
    }
}