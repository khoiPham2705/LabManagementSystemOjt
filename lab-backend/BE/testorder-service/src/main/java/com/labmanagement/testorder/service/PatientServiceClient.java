package com.labmanagement.testorder.service;

import com.labmanagement.testorder.client.PatientClient;
import com.labmanagement.testorder.dto.MedicalRecordDetailsDTO;
import com.labmanagement.testorder.dto.PatientSummaryDTO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import java.util.Optional;

@Component
public class PatientServiceClient {

    private final PatientClient patientClient;

    public PatientServiceClient(PatientClient patientClient) {
        this.patientClient = patientClient;
    }

    private static Mono<? extends Throwable> handleClientError(ClientResponse response) {
        return response.bodyToMono(String.class)
                .flatMap(errorBody -> {
                    HttpStatus statusCode = (HttpStatus) response.statusCode();
                    return Mono.error(new WebClientResponseException(
                            statusCode.value(),
                            "Patient Service Client Error: " + statusCode.getReasonPhrase(),
                            response.headers().asHttpHeaders(),
                            errorBody.getBytes(),
                            null));
                });
    }

    public Optional<PatientSummaryDTO> getPatientByCode(String patientCode) {
        try {

            String fullPath = "/patients/code/" + patientCode;

            PatientSummaryDTO patient = this.patientClient.getClient().get()
                    .uri(fullPath)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(), PatientServiceClient::handleClientError)
                    .bodyToMono(PatientSummaryDTO.class)
                    .block();

            return Optional.ofNullable(patient);

        } catch (WebClientResponseException ex) {

            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Optional.empty();
            }

            throw new RuntimeException("Lỗi giao tiếp với Patient Service: " + ex.getMessage(), ex);
        }
    }

    public boolean checkMedicalRecordExists(String mrCode) {
        String fullPath = "/medical-records/code/" + mrCode;

        try {
            this.patientClient.getClient().get()
                    .uri(fullPath)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(), PatientServiceClient::handleClientError)
                    .toBodilessEntity() 
                    .block();
            return true; 

        } catch (WebClientResponseException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                return false;
            }
            throw new RuntimeException("Error checking Medical Record existence: " + ex.getMessage(), ex);
        }
    }

    public Optional<MedicalRecordDetailsDTO> getMedicalRecordDetailsByCode(String mrCode) {
        String fullPath = "/medical-records/code/" + mrCode;

        try {
            MedicalRecordDetailsDTO mrDetails = this.patientClient.getClient().get()
                    .uri(fullPath)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError(), PatientServiceClient::handleClientError)
                    .bodyToMono(MedicalRecordDetailsDTO.class)
                    .block();

            return Optional.ofNullable(mrDetails);

        } catch (WebClientResponseException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                return Optional.empty(); 
            }
            throw new RuntimeException("Error fetching Medical Record details: " + ex.getMessage(), ex);
        }
    }

}