package com.labmanagement.testorder.controller;

import com.labmanagement.testorder.dto.TestOrderInputDTO;
import com.labmanagement.testorder.dto.TestOrderOutputDTO;
import com.labmanagement.testorder.service.TestOrderService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class TestOrderControllerTest {

    @Mock TestOrderService service;
    private AutoCloseable mocks;
    private TestOrderController controller;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        controller = new TestOrderController(service);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("user-1", null));
    }

    @AfterEach
    void tearDown() throws Exception {
        SecurityContextHolder.clearContext();
        mocks.close();
    }

    @Test
    void createTestOrderSuccess() {
        TestOrderInputDTO input = new TestOrderInputDTO();
        input.setPatientCode("PAT-1");

        TestOrderOutputDTO out = TestOrderOutputDTO.builder().orderCode("ORD-1").build();

        given(service.createTestOrder(input, "user-1")).willReturn(out);

        ResponseEntity<?> res = controller.createTestOrder(input);

        assertEquals(HttpStatus.CREATED, res.getStatusCode());
        assertTrue(((java.util.Map<?,?>)res.getBody()).get("message").toString().contains("New test order created"));
        assertNotNull(((java.util.Map<?,?>)res.getBody()).get("data"));
    }

    @Test
    void createTestOrderServiceThrows() {
        TestOrderInputDTO input = new TestOrderInputDTO();
        input.setPatientCode("BAD");

        given(service.createTestOrder(input, "user-1")).willThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid details"));

        ResponseEntity<?> res = controller.createTestOrder(input);

        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        assertEquals(400, ((java.util.Map<?,?>)res.getBody()).get("status"));
    }

    @Test
    void getAllOrdersNoData() {
        given(service.getAllTestOrder(null, "createdAt", "desc", null, null, 1, 10, "user-1"))
                .willReturn(Page.empty());

        ResponseEntity<?> res = controller.getAllOrders(null, "createdAt", "desc", null, null, 1, 10);

        assertEquals(HttpStatus.OK, res.getStatusCode());
        var body = (java.util.Map<?,?>) res.getBody();
        assertEquals("No Data", body.get("message"));
        assertTrue(((java.util.List<?>)body.get("records")).isEmpty());
    }

    @Test
    void getAllOrdersWithData() {
        TestOrderOutputDTO dto = TestOrderOutputDTO.builder().id("OID").orderCode("ORD-1").build();
        var page = new org.springframework.data.domain.PageImpl<>(java.util.List.of(dto));

        given(service.getAllTestOrder(null, "createdAt", "desc", null, null, 1, 10, "user-1")).willReturn(page);

        ResponseEntity<?> res = controller.getAllOrders(null, "createdAt", "desc", null, null, 1, 10);
        assertEquals(HttpStatus.OK, res.getStatusCode());
        var body = (java.util.Map<?,?>) res.getBody();
        assertEquals(1, ((java.util.List<?>)body.get("records")).size());
        assertEquals(1, body.get("page") != null ? (int)body.get("page") : 1);
    }

    @Test
    void getDetailedOrderSuccessAndNotFound() {
        TestOrderOutputDTO dto = TestOrderOutputDTO.builder().id("ORDER-123").patientName("X").build();
        given(service.getDetailedTestOrder("ORDER-123", "user-1")).willReturn(dto);

        ResponseEntity<?> ok = controller.getDetailedOrder("ORDER-123");
        assertEquals(HttpStatus.OK, ok.getStatusCode());

        given(service.getDetailedTestOrder("BAD", "user-1")).willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));
        ResponseEntity<?> notFound = controller.getDetailedOrder("BAD");
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
    }

    @Test
    void modifyAndDeletePathsCovered() {
        // modify success
        var upd = new com.labmanagement.testorder.dto.TestOrderUpdateDTO();
        upd.setPatientName("Jane");
        TestOrderOutputDTO out = TestOrderOutputDTO.builder().patientName("Jane").build();
        given(service.modifyTestOrder("ID", upd, "user-1")).willReturn(out);

        ResponseEntity<?> modify = controller.modifyTestOrder("ID", upd);
        assertEquals(HttpStatus.OK, modify.getStatusCode());

        // delete success
        given(service.hasActiveTestOrders("MR-1")).willReturn(false);
        // deleteTestOrder returns void; ensure it doesn't throw
        ResponseEntity<?> del = controller.deleteTestOrder("ID");
        // deleteTestOrder will call service.deleteTestOrder and we didn't stub it => no exception
        assertEquals(HttpStatus.OK, del.getStatusCode());
    }

    @Test
    void reviewWithHl7_parsingAndExceptionHandled() {
        var dto = new com.labmanagement.testorder.dto.HL7ReviewDTO();
        dto.setRawPayload("abc");

        TestOrderOutputDTO out = TestOrderOutputDTO.builder().orderCode("x").build();
        given(service.reviewOrderWithHl7("ID", "abc", "user-1", "Reviewed")).willReturn(out);

        ResponseEntity<?> ok = controller.reviewTestOrderWithHl7("ID", dto);
        assertEquals(HttpStatus.OK, ok.getStatusCode());

        // now cause service to throw ResponseStatusException with JSON-like reason
        given(service.reviewOrderWithHl7("ID2", "abc", "user-1", "Reviewed"))
                .willThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "{field=invalid, other=err}"));

        ResponseEntity<?> resp = controller.reviewTestOrderWithHl7("ID2", dto);
        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        var body = (java.util.Map<?,?>) resp.getBody();
        assertTrue(body.containsKey("errors"));
    }

    @Test
    void checkActiveOrdersAndExports() {
        given(service.hasActiveTestOrders("MR-A")).willReturn(true);
        ResponseEntity<?> r = controller.checkActiveOrders("MR-A");
        assertEquals(HttpStatus.OK, r.getStatusCode());
        assertEquals(true, ((java.util.Map<?,?>)r.getBody()).get("hasActiveOrders"));

        given(service.downloadExcelReport("user-1")).willReturn(java.util.Map.of("filename","f.xlsx","data", new byte[]{1}));
        var excel = controller.startExcelExport();
        assertEquals(HttpStatus.OK, excel.getStatusCode());

        // excel failure
        given(service.downloadExcelReport("user-1")).willThrow(new RuntimeException("boom"));
        try {
            controller.startExcelExport();
            fail("Expected ResponseStatusException");
        } catch (ResponseStatusException e) {
            // controller wraps runtime errors as INTERNAL_SERVER_ERROR for excel
            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, e.getStatusCode());
        }

        given(service.generatePdfReportForDownload("ID")).willReturn(java.util.Map.of("filename","f.pdf","data", new byte[]{2}));
        var pdf = controller.startPdfPrint("ID");
        assertEquals(HttpStatus.OK, pdf.getStatusCode());

        given(service.generatePdfReportForDownload("ID2")).willThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "NotFound"));
        try {
            controller.startPdfPrint("ID2");
            fail("should throw");
        } catch (ResponseStatusException e) {
            assertEquals(HttpStatus.NOT_FOUND, e.getStatusCode());
        }
    }

    @Test
    void comment_and_email_and_aiPaths() {
        // add comment
        var comment = new com.labmanagement.testorder.dto.CommentCreateDTO();
        comment.setMessage("hey");
        TestOrderOutputDTO out = TestOrderOutputDTO.builder().comments(java.util.List.of(new com.labmanagement.testorder.model.TestOrder.CommentEntry("hey","user-1"))).build();
        given(service.addComment("OID", comment, "user-1")).willReturn(out);

        var res = controller.addComment("OID", comment);
        assertEquals(HttpStatus.CREATED, res.getStatusCode());

        // modify
        var update = new com.labmanagement.testorder.dto.CommentUpdateDTO();
        update.setMessage("u");
        given(service.modifyComment("OID", "CID", update, "user-1")).willReturn(out);
        var mod = controller.modifyComment("OID", "CID", update);
        assertEquals(HttpStatus.OK, mod.getStatusCode());

        // delete
        var del = controller.deleteComment("OID", "CID");
        assertEquals(HttpStatus.OK, del.getStatusCode());

        // send email
        org.mockito.Mockito.doNothing().when(service).emailReportToPatient("OID", "user-1");
        var email = controller.sendEmailToPatient("OID");
        assertEquals(HttpStatus.OK, email.getStatusCode());

        // ai review
        given(service.aiReviewResults("OID", "user-1")).willReturn(out);
        var ai = controller.aiReviewTestOrder("OID");
        assertEquals(HttpStatus.OK, ai.getStatusCode());

    }

    @Test
    void exceptionHandlers_forValidationAndUnreadable() {
        ResponseStatusException ex = new ResponseStatusException(HttpStatus.BAD_REQUEST, "Simple message");
        var resp = controller.handleServiceValidationErrors(ex);
        assertEquals(400, ((java.util.Map<?,?>)resp.getBody()).get("status"));

        ResponseStatusException ex2 = new ResponseStatusException(HttpStatus.BAD_REQUEST, "{x=1}");
        var resp2 = controller.handleServiceValidationErrors(ex2);
        assertTrue(((java.util.Map<?,?>)resp2.getBody()).containsKey("errors"));

        // MethodArgumentNotValidException
        MethodArgumentNotValidException manv = mock(MethodArgumentNotValidException.class);
        BindingResult br = mock(BindingResult.class);
        given(manv.getBindingResult()).willReturn(br);
        given(br.getFieldErrors()).willReturn(java.util.List.of(new FieldError("obj","f","msg")));

        var bad = controller.handleValidationErrors(manv);
        assertEquals(HttpStatus.BAD_REQUEST, bad.getStatusCode());

        // HttpMessageNotReadable
        var hmr = new HttpMessageNotReadableException("x");
        var bad2 = controller.handleHttpMessageNotReadable(hmr);
        assertEquals(HttpStatus.BAD_REQUEST, bad2.getStatusCode());

        // cause is InvalidFormatException - should return detailed message with field name
        com.fasterxml.jackson.databind.exc.InvalidFormatException invalidFormatEx = org.mockito.Mockito.mock(com.fasterxml.jackson.databind.exc.InvalidFormatException.class);
        com.fasterxml.jackson.databind.JsonMappingException.Reference ref = new com.fasterxml.jackson.databind.JsonMappingException.Reference(null, "dateField");
        org.mockito.BDDMockito.given(invalidFormatEx.getPath()).willReturn(java.util.List.of(ref));

        var hmr2 = new org.springframework.http.converter.HttpMessageNotReadableException("x", invalidFormatEx);
        var bad3 = controller.handleHttpMessageNotReadable(hmr2);
        assertEquals(HttpStatus.BAD_REQUEST, bad3.getStatusCode());
        assertTrue(bad3.getBody().toString().contains("dateField"));
    }

}
