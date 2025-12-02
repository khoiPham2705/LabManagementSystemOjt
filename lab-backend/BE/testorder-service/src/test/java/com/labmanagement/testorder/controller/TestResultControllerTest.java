package com.labmanagement.testorder.controller;

import com.labmanagement.testorder.dto.RawResultInputDTO;
import com.labmanagement.testorder.dto.TestResultOutputDTO;
import com.labmanagement.testorder.service.TestResultService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

class TestResultControllerTest {

    @Mock TestResultService service;
    private AutoCloseable mocks;
    private TestResultController controller;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        controller = new TestResultController(service);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    void ingestRawResult_success_and_serviceThrown() throws Exception {
        RawResultInputDTO dto = new RawResultInputDTO();
        dto.setRawPayload("hl7 payload");

        // default path: service does not throw
        org.mockito.Mockito.doNothing().when(service).saveRawResultToQueueAndProcess(dto, "anonymous");

        ResponseEntity<?> ok = controller.ingestRawResult(dto);
        assertEquals(HttpStatus.ACCEPTED, ok.getStatusCode());

        // service throws validation error
        org.mockito.Mockito.doThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "{x=1}")).when(service).saveRawResultToQueueAndProcess(dto, "anonymous");
        ResponseEntity<?> resp = controller.ingestRawResult(dto);
        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
    }

    @Test
    void getResultsByIds_and_getDetailed() {
        var idList = java.util.List.of("R1","R2");
        var r1 = new TestResultOutputDTO();
        r1.setId("R1");
        given(service.getResultsByIds(idList)).willReturn(java.util.List.of(r1));

        ResponseEntity<java.util.List<TestResultOutputDTO>> listResp = controller.getTestResultsByIds(idList);
        assertEquals(HttpStatus.OK, listResp.getStatusCode());
        assertEquals(1, listResp.getBody().size());

        // get detailed (controller uses GatewayUserUtil.getCurrentUserId -> via SecurityContext)
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("user-1", null));
        var dto = new TestResultOutputDTO();
        dto.setId("R1");
        given(service.getTestResultById("R1", "user-1")).willReturn(dto);

        ResponseEntity<?> ok = controller.getDetailedOrder("R1");
        assertEquals(HttpStatus.OK, ok.getStatusCode());

        // not found
        given(service.getTestResultById("X", "user-1")).willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "missing"));
        ResponseEntity<?> notFound = controller.getDetailedOrder("X");
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
    }

    @Test
    void handlers_for_errors() {
        ResponseStatusException ex = new ResponseStatusException(HttpStatus.BAD_REQUEST, "{a=1}");
        var r = controller.handleServiceValidationErrors(ex);
        assertEquals(HttpStatus.BAD_REQUEST, r.getStatusCode());
        assertTrue(((java.util.Map<?,?>)r.getBody()).containsKey("errors"));

        ResponseStatusException ex2 = new ResponseStatusException(HttpStatus.BAD_REQUEST, "plain");
        var r2 = controller.handleServiceValidationErrors(ex2);
        assertEquals(HttpStatus.BAD_REQUEST, r2.getStatusCode());

        // Handle validation exception (mock)
        org.springframework.web.bind.MethodArgumentNotValidException manv = org.mockito.Mockito.mock(org.springframework.web.bind.MethodArgumentNotValidException.class);
        org.springframework.validation.BindingResult br = org.mockito.Mockito.mock(org.springframework.validation.BindingResult.class);
        given(manv.getBindingResult()).willReturn(br);
        given(br.getFieldErrors()).willReturn(java.util.List.of(new org.springframework.validation.FieldError("o","f","msg")));

        var bad = controller.handleValidationErrors(manv);
        assertEquals(HttpStatus.BAD_REQUEST, bad.getStatusCode());

        var unreadable = new org.springframework.http.converter.HttpMessageNotReadableException("x");
        var bad2 = controller.handleHttpMessageNotReadable(unreadable);
        assertEquals(HttpStatus.BAD_REQUEST, bad2.getStatusCode());
    }
}
