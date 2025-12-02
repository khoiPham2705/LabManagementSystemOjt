package com.labmanagement.testorder.service;

import com.labmanagement.testorder.client.PatientClient;
import com.labmanagement.testorder.dto.MedicalRecordDetailsDTO;
import com.labmanagement.testorder.dto.PatientSummaryDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.ResponseEntity;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PatientServiceClientTest {

    @Mock
    PatientClient patientClient;

    PatientServiceClient svc;

    @BeforeEach
    void setUp() {
        svc = new PatientServiceClient(patientClient);
    }

    @Test
    void getPatientByCode_returnsPatient() {
        WebClient client = mock(WebClient.class);
        WebClient.RequestHeadersSpec rspec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.RequestHeadersUriSpec req = org.mockito.Mockito.mock(WebClient.RequestHeadersUriSpec.class, invocation -> {
            if ("uri".equals(invocation.getMethod().getName())) {
                return rspec;
            }
            return org.mockito.Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
        WebClient.ResponseSpec resp = mock(WebClient.ResponseSpec.class);

        PatientSummaryDTO p = new PatientSummaryDTO();
        p.setPatientCode("PAT-X");

        given(patientClient.getClient()).willReturn(client);
        given(client.get()).willReturn(req);
        org.mockito.Mockito.doAnswer(invocation -> rspec).when(req).uri(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.<Object[]>any());
        given(rspec.retrieve()).willReturn(resp);
        given(resp.onStatus(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any())).willReturn(resp);
        given(resp.bodyToMono(PatientSummaryDTO.class)).willReturn(Mono.just(p));

        Optional<PatientSummaryDTO> out = svc.getPatientByCode("PAT-X");

        assertTrue(out.isPresent());
        assertEquals("PAT-X", out.get().getPatientCode());
    }

    @Test
    void getPatientByCode_handlesNotFound() {
        WebClient client = mock(WebClient.class);
        WebClient.RequestHeadersSpec rspec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.RequestHeadersUriSpec req = org.mockito.Mockito.mock(WebClient.RequestHeadersUriSpec.class, invocation -> {
            if ("uri".equals(invocation.getMethod().getName())) {
                return rspec;
            }
            return org.mockito.Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
        WebClient.ResponseSpec resp = mock(WebClient.ResponseSpec.class);

        given(patientClient.getClient()).willReturn(client);
        given(client.get()).willReturn(req);
        org.mockito.Mockito.doAnswer(invocation -> rspec).when(req).uri(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.<Object[]>any());
        given(rspec.retrieve()).willReturn(resp);
        given(resp.onStatus(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any())).willReturn(resp);
        // Simulate 404 by returning a Mono.error with WebClientResponseException
        given(resp.bodyToMono(PatientSummaryDTO.class)).willReturn(Mono.error(new org.springframework.web.reactive.function.client.WebClientResponseException(
                "notfound", 404, "Not Found", null, null, null)));

        Optional<PatientSummaryDTO> out = svc.getPatientByCode("PAT-NF");

        assertTrue(out.isEmpty());
    }

    @Test
    void checkMedicalRecordExists_trueAndFalse() {
        WebClient client = mock(WebClient.class);
        WebClient.RequestHeadersSpec rspec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.RequestHeadersUriSpec req = org.mockito.Mockito.mock(WebClient.RequestHeadersUriSpec.class, invocation -> {
            if ("uri".equals(invocation.getMethod().getName())) {
                return rspec;
            }
            return org.mockito.Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
        WebClient.ResponseSpec resp = mock(WebClient.ResponseSpec.class);

        given(patientClient.getClient()).willReturn(client);
        given(client.get()).willReturn(req);
        org.mockito.Mockito.doAnswer(invocation -> rspec).when(req).uri(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.<Object[]>any());
        given(rspec.retrieve()).willReturn(resp);
        given(resp.onStatus(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any())).willReturn(resp);
        given(resp.toBodilessEntity()).willReturn(Mono.just(ResponseEntity.ok().build()));

        assertTrue(svc.checkMedicalRecordExists("MR-1"));

        // 404 -> false
        WebClient.ResponseSpec resp404 = mock(WebClient.ResponseSpec.class);
        given(rspec.retrieve()).willReturn(resp404);
        given(resp404.onStatus(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any())).willReturn(resp404);
        given(resp404.toBodilessEntity()).willReturn(Mono.error(new org.springframework.web.reactive.function.client.WebClientResponseException(
                "notfound", 404, "Not Found", null, null, null)));

        assertFalse(svc.checkMedicalRecordExists("MR-NF"));
    }

    @Test
    void getMedicalRecordDetailsByCode_returnsValueOrEmpty() {
        WebClient client = mock(WebClient.class);
        WebClient.RequestHeadersSpec rspec = mock(WebClient.RequestHeadersSpec.class);
        WebClient.RequestHeadersUriSpec req = org.mockito.Mockito.mock(WebClient.RequestHeadersUriSpec.class, invocation -> {
            if ("uri".equals(invocation.getMethod().getName())) {
                return rspec;
            }
            return org.mockito.Mockito.RETURNS_DEFAULTS.answer(invocation);
        });
        WebClient.ResponseSpec resp = mock(WebClient.ResponseSpec.class);

        given(patientClient.getClient()).willReturn(client);
        given(client.get()).willReturn(req);
        org.mockito.Mockito.doAnswer(invocation -> rspec).when(req).uri(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.<Object[]>any());
        given(rspec.retrieve()).willReturn(resp);
        given(resp.onStatus(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any())).willReturn(resp);

        MedicalRecordDetailsDTO mr = new MedicalRecordDetailsDTO(){public String getPatientCode(){return "PAT-1";}};
        given(resp.bodyToMono(MedicalRecordDetailsDTO.class)).willReturn(Mono.just(mr));

        Optional<MedicalRecordDetailsDTO> out = svc.getMedicalRecordDetailsByCode("MR-2");
        assertTrue(out.isPresent());
        assertEquals("PAT-1", out.get().getPatientCode());

        // not found
        org.mockito.Mockito.doAnswer(invocation -> rspec).when(req).uri(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.<Object[]>any());
        WebClient.ResponseSpec resp404 = mock(WebClient.ResponseSpec.class);
        given(rspec.retrieve()).willReturn(resp404);
        given(resp404.onStatus(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any())).willReturn(resp404);
        given(resp404.bodyToMono(MedicalRecordDetailsDTO.class)).willReturn(Mono.error(new org.springframework.web.reactive.function.client.WebClientResponseException(
                "notfound", 404, "Not Found", null, null, null)));

        Optional<MedicalRecordDetailsDTO> out2 = svc.getMedicalRecordDetailsByCode("MR-404");
        assertTrue(out2.isEmpty());
    }
}
