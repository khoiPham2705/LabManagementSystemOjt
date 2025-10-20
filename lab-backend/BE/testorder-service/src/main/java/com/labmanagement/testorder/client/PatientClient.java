package com.labmanagement.testorder.client; 

import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class PatientClient {

    private final WebClient webClient;
    
  
    private static final String PATIENT_SERVICE_NAME = "http://PATIENT-SERVICE"; 

    public PatientClient(WebClient.Builder webClientBuilder) {
       
        this.webClient = webClientBuilder
                .baseUrl(PATIENT_SERVICE_NAME) 
                .build();
    }

    
    public WebClient getClient() {
        return webClient;
    }
}