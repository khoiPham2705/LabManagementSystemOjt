package com.labmanagement.testorder.controller;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;

import com.labmanagement.testorder.service.TestOrderService;
import com.labmanagement.testorder.dto.CommentCreateDTO;
import com.labmanagement.testorder.dto.CommentUpdateDTO;
import com.labmanagement.testorder.dto.PatientSummaryDTO;
import com.labmanagement.testorder.dto.TestOrderInputDTO;
import com.labmanagement.testorder.dto.TestOrderOutputDTO;
import com.labmanagement.testorder.dto.TestOrderUpdateDTO;
import com.labmanagement.testorder.dto.TestResultReviewDTO;
import com.labmanagement.testorder.model.TestOrder;
import com.labmanagement.testorder.dto.HL7ReviewDTO;
import com.labmanagement.testorder.util.GatewayUserUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.net.MalformedURLException;
import java.io.IOException;
import org.springframework.core.io.ByteArrayResource;

import java.util.Date;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/test-orders")
public class TestOrderController {

    private final TestOrderService testOrderService;

    public TestOrderController(TestOrderService testOrderService) {
        this.testOrderService = testOrderService;
    }

    // CREATE
    @Operation(summary = "Create a new patient's test order ")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Test order created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data or business rule violation"),
            @ApiResponse(responseCode = "500", description = "Internal error or communication failure")
    })
    @PostMapping
    @PreAuthorize("hasAuthority('CREATE_TEST_ORDER')")
    public ResponseEntity<?> createTestOrder(@Valid @RequestBody TestOrderInputDTO dto) {
        try {
            String userId = GatewayUserUtil.getCurrentUserId();
            TestOrderOutputDTO savedDTO = testOrderService.createTestOrder(dto, userId);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "status", 201,
                    "message", "New test order created successfully",
                    "data", savedDTO));

        } catch (ResponseStatusException e) {

            return ResponseEntity.status(e.getStatusCode()).body(Map.of(
                    "status", e.getStatusCode().value(),
                    "message", e.getReason()));

        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "status", 500,
                    "message", "Failed to create test order: " + e.getMessage()));
        }
    }

    // GET ALL
    @Operation(summary = "Get all test orders with search, filter, sort, and pagination")
    @GetMapping
    @PreAuthorize("hasAuthority('VIEW_TEST_ORDER')")
    public ResponseEntity<?> getAllOrders(
            @RequestParam(required = false) @Schema(description = "Keyword to search (matches Order Code, Patient Name)") String search,
            @RequestParam(required = false, defaultValue = "createdAt") @Schema(description = "Field to sort by", allowableValues = {
                    "orderCode", "patientCode", "patientName", "status", "createdAt" }) String sortBy,
            @RequestParam(required = false, defaultValue = "desc") @Schema(description = "Sort order direction", allowableValues = {
                    "asc", "desc" }) String sortOrder,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Schema(description = "Filter: start date (yyyy-MM-dd)") Date startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Schema(description = "Filter: start date (yyyy-MM-dd)") Date endDate,
            @RequestParam(defaultValue = "1") @Schema(description = "Page number (starts from 1)") int page,
            @RequestParam(defaultValue = "10") @Schema(description = "Number of records per page") int limit) {
        try {
            String userId = GatewayUserUtil.getCurrentUserId();
            Page<TestOrderOutputDTO> records = testOrderService.getAllTestOrder(
                    search, sortBy, sortOrder, startDate, endDate, page, limit, userId);

            if (records.isEmpty()) {

                return ResponseEntity.ok(Map.of("message", "No Data", "records", new ArrayList<>()));
            }

            Map<String, Object> response = new HashMap<>();
            response.put("page", page);
            response.put("limit", limit);
            response.put("total", records.getTotalElements());
            response.put("records", records.getContent());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Internal error: " + e.getMessage()));
        }
    }

    // GET DETAIL
    @Operation(summary = "View detailed patient's test order by ID ")
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('VIEW_TEST_ORDER')")
    public ResponseEntity<?> getDetailedOrder(@PathVariable String id) {
        try {
            String userId = GatewayUserUtil.getCurrentUserId();
            TestOrderOutputDTO detail = testOrderService.getDetailedTestOrder(id, userId);

            return ResponseEntity.ok(detail);
            // Map.of("data", detail)
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Internal error: " + e.getMessage()));
        }
    }

    // PATCH - UPDATE
    @Operation(summary = "Modify patient's test order details ")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input or no changes detected"),
            @ApiResponse(responseCode = "404", description = "Test order not found")
    })
    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('UPDATE_TEST_ORDER')")
    public ResponseEntity<?> modifyTestOrder(
            @PathVariable String id,
            @Valid @RequestBody TestOrderUpdateDTO dto) {

        try {
            String userId = GatewayUserUtil.getCurrentUserId();

            TestOrderOutputDTO updatedDTO = testOrderService.modifyTestOrder(id, dto, userId);

            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "Test order updated successfully",
                    "data", updatedDTO));

        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of(
                    "status", e.getStatusCode().value(),
                    "message", e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Internal error: " + e.getMessage()));
        }
    }

    // DELETE (SOFT DELETE)
    @Operation(summary = "Delete (Soft Delete) a test order by ID ")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Test order not found"),
            @ApiResponse(responseCode = "409", description = "Test order already deleted")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DELETE_TEST_ORDER')")
    public ResponseEntity<Map<String, Object>> deleteTestOrder(@PathVariable String id) {
        try {
            String userId = GatewayUserUtil.getCurrentUserId();

            testOrderService.deleteTestOrder(id, userId);

            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "Test order soft-deleted successfully"));

        } catch (ResponseStatusException e) {

            return ResponseEntity.status(e.getStatusCode()).body(Map.of(
                    "status", e.getStatusCode().value(),
                    "message", e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Internal error: " + e.getMessage()));
        }
    }

    @PatchMapping("/{id}/review")
    @PreAuthorize("hasAuthority('UPDATE_TEST_ORDER')")
    @Operation(summary = "Manual Review: Approve results or make minor adjustments")
    public ResponseEntity<TestOrderOutputDTO> reviewTestOrder(
            @PathVariable String id,
            @RequestBody @Valid TestResultReviewDTO dto) {
        
        String userId = GatewayUserUtil.getCurrentUserId(); 
        
        TestOrderOutputDTO updatedOrder = testOrderService.reviewResultsManual(id, dto, userId);
        
        return ResponseEntity.ok(updatedOrder);
    }

    @Operation(summary = "Review and finalize a completed test order", description = "Updates order status from COMPLETED to REVIEWED, allowing minor result adjustments.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order status updated to Reviewed."),
            @ApiResponse(responseCode = "400", description = "Validation failed (e.g., value out of range)."),
            @ApiResponse(responseCode = "404", description = "Test order or result not found."),
            @ApiResponse(responseCode = "409", description = "Order not in 'Completed' status.")
    })
    @PatchMapping("/{id}/review-hl7")
    @PreAuthorize("hasAuthority('UPDATE_TEST_ORDER')")
    public ResponseEntity<?> reviewTestOrderWithHl7(@PathVariable String id, @Valid @RequestBody HL7ReviewDTO dto) {
        try {
            String userId = GatewayUserUtil.getCurrentUserId(); 

            TestOrderOutputDTO updatedDTO = testOrderService.reviewOrderWithHl7(id, dto.getRawPayload(), userId, "Reviewed");

            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "Order reviewed and corrected successfully.",
                    "data", updatedDTO));

        } catch (ResponseStatusException e) {
            return handleServiceValidationErrors(e); 
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Internal error: " + e.getMessage()));
        }
    }

    @Operation(summary = "Check for active test orders by Medical Record code",
               description = "Used by PatientService to prevent deletion of linked records.")
    @GetMapping("/status/check-active")
    public ResponseEntity<Map<String, Boolean>> checkActiveOrders(
            @RequestParam String mrCode) {
        
        boolean hasActive = testOrderService.hasActiveTestOrders(mrCode);
        

        return ResponseEntity.ok(Map.of("hasActiveOrders", hasActive));
    }

    @Operation(summary = "Download Excel export (Synchronous)", tags = "Reporting")
    @GetMapping("/export-excel") // 💡 ĐÃ ĐỔI THÀNH GET
    @PreAuthorize("hasAuthority('VIEW_TEST_ORDER')")
    public ResponseEntity<Resource> startExcelExport() {
        String userId = GatewayUserUtil.getCurrentUserId();
        try {
            Map<String, Object> result = testOrderService.downloadExcelReport(userId);
            
            String filename = (String) result.get("filename");
            byte[] data = (byte[]) result.get("data");
            ByteArrayResource resource = new ByteArrayResource(data);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .contentLength(data.length)
                    .body(resource);

        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error generating Excel", e);
        }
    }

    @Operation(summary = "Download PDF report (Synchronous)", tags = "Reporting")
    @GetMapping("/{id}/print-pdf") 
    public ResponseEntity<Resource> startPdfPrint(@PathVariable String id) {
        String userId = GatewayUserUtil.getCurrentUserId();
        try {
            Map<String, Object> result = testOrderService.generatePdfReportForDownload(id);
            
            String filename = (String) result.get("filename");
            byte[] data = (byte[]) result.get("data");
            ByteArrayResource resource = new ByteArrayResource(data);

            // Trả về file PDF trực tiếp
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .contentLength(data.length)
                    .body(resource);

        } catch (ResponseStatusException e) {
            throw e; 
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error generating PDF", e);
        }
    }


    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> handleServiceValidationErrors(ResponseStatusException ex) {
        HttpStatus status = (HttpStatus) ex.getStatusCode();
        String reason = ex.getReason();

        
        if (reason != null && reason.startsWith("{") && reason.endsWith("}")) {
            try {
           
                Map<String, String> errors = Arrays.stream(reason.substring(1, reason.length() - 1).split(", "))
                        .map(s -> s.split("=", 2)) 
                        .collect(Collectors.toMap(
                                a -> a[0].trim(),
                                a -> a.length > 1 ? a[1].trim() : "",
                                (a, b) -> a));

                return ResponseEntity.status(status).body(Map.of(
                        "status", status.value(),
                        "message", "Validation failed (Service Layer)",
                        "errors", errors)); 
            } catch (Exception parseException) {
             
                return ResponseEntity.status(status).body(Map.of(
                        "status", status.value(),
                        "message", reason));
            }
        }

   
        return ResponseEntity.status(status).body(Map.of(
                "status", status.value(),
                "message", reason != null ? reason : status.getReasonPhrase()));
    }


    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<?> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .collect(Collectors.toMap(
                        err -> err.getField(),
                        err -> err.getDefaultMessage(),
                        (a, b) -> a));

        return ResponseEntity.badRequest().body(Map.of(
                "status", 400,
                "message", "Validation failed ",
                "errors", fieldErrors));
    }
    @ExceptionHandler(org.springframework.http.converter.HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<?> handleHttpMessageNotReadable(
            org.springframework.http.converter.HttpMessageNotReadableException ex) {

        Throwable cause = ex.getCause();
 
        if (cause instanceof com.fasterxml.jackson.databind.exc.InvalidFormatException invalidFormatEx) {
            
 
            String fieldName = "unknown";
            if (invalidFormatEx.getPath() != null && !invalidFormatEx.getPath().isEmpty()) {
                fieldName = invalidFormatEx.getPath().get(0).getFieldName();
            }

       
            String message = String.format("Invalid format for field '%s'. Expected format: yyyy-MM-dd", fieldName);

            return ResponseEntity.badRequest().body(Map.of(
                    "status", 400,
                    "message", message));
        }

    
        return ResponseEntity.badRequest().body(Map.of(
                "status", 400,
                "message", "Invalid request body format or missing required fields."));
    }
    
    @Operation(summary = "Add a new comment or reply to a test order", tags = "Comment Management")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Comment created successfully"),
            @ApiResponse(responseCode = "404", description = "Test order or Parent Comment not found")
    })
    @PostMapping("/{orderId}/comments")
    public ResponseEntity<?> addComment(
            @PathVariable String orderId,
            @Valid @RequestBody CommentCreateDTO dto) {
        
        try {
            String userId = GatewayUserUtil.getCurrentUserId(); 
            TestOrderOutputDTO updatedOrder = testOrderService.addComment(orderId, dto, userId);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "status", 201,
                    "message", "Comment added successfully.",
                    "data", updatedOrder));

        } catch (ResponseStatusException e) {
            return handleServiceValidationErrors(e);
        }
    }

    @Operation(summary = "Modify an existing comment on a test order", tags = "Comment Management")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comment updated successfully"),
            @ApiResponse(responseCode = "400", description = "Comment cannot be empty"),
            @ApiResponse(responseCode = "404", description = "Test order or Comment not found")
    })
    @PatchMapping("/{orderId}/comments/{commentId}")
    @PreAuthorize("hasAuthority('UPDATE_TEST_ORDER')")
    public ResponseEntity<?> modifyComment(
            @PathVariable String orderId,
            @PathVariable String commentId,
            @Valid @RequestBody CommentUpdateDTO dto) {
        
        try {
            String userId = GatewayUserUtil.getCurrentUserId(); 
            TestOrderOutputDTO updatedOrder = testOrderService.modifyComment(orderId, commentId, dto, userId);
            
            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "Comment updated successfully.",
                    "data", updatedOrder));

        } catch (ResponseStatusException e) {
            return handleServiceValidationErrors(e);
        }
    }

    @Operation(summary = "Delete an existing comment from a test order", tags = "Comment Management")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comment deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Test order or Comment not found")
    })
    @DeleteMapping("/{orderId}/comments/{commentId}")
    @PreAuthorize("hasAuthority('UPDATE_TEST_ORDER')")
    public ResponseEntity<?> deleteComment(
            @PathVariable String orderId,
            @PathVariable String commentId) {
        
        try {
            String userId = GatewayUserUtil.getCurrentUserId();
            testOrderService.deleteComment(orderId, commentId, userId);
            
            return ResponseEntity.ok(Map.of(
                    "status", 200,
                    "message", "Comment deleted successfully."));

        } catch (ResponseStatusException e) {
            return handleServiceValidationErrors(e); 
        }
    }

    @Operation(summary = "Send PDF report to Patient's Email", tags = "Reporting")
    @PostMapping("/{id}/email-patient")
    @PreAuthorize("hasAuthority('VIEW_TEST_ORDER')") 
    public ResponseEntity<?> sendEmailToPatient(@PathVariable String id) {
        try {
            String userId = GatewayUserUtil.getCurrentUserId();
            
            testOrderService.emailReportToPatient(id, userId);
            
            return ResponseEntity.ok(Map.of(
                "status", 200, 
                "message", "Email sent successfully to patient."
            ));

        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Error sending email: " + e.getMessage()));
        }
    }

    @PatchMapping("/{id}/ai-review")
    @PreAuthorize("hasAuthority('UPDATE_TEST_ORDER')")
    public ResponseEntity<?> aiReviewTestOrder(@PathVariable String id) {
        try {
            String userId = GatewayUserUtil.getCurrentUserId();
            TestOrderOutputDTO updatedDTO = testOrderService.aiReviewResults(id, userId);
            
            return ResponseEntity.ok(Map.of(
                "status", 200, 
                "message", "AI Review completed successfully.", 
                "data", updatedDTO
            ));
        } catch (Exception e) {
             return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }

}