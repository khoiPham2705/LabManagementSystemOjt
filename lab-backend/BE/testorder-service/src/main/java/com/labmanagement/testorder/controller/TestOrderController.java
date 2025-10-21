package com.labmanagement.testorder.controller;

import com.labmanagement.testorder.service.TestOrderService;
import com.labmanagement.testorder.dto.TestOrderInputDTO;
import com.labmanagement.testorder.dto.TestOrderOutputDTO;
import com.labmanagement.testorder.model.TestOrder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/test-orders")
public class TestOrderController {

    private final TestOrderService testOrderService;

    public TestOrderController(TestOrderService testOrderService) {
        this.testOrderService = testOrderService;
    }

    @Operation(summary = "Create a new patient's test order (3.5.1.3)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Test order created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data or business rule violation"),
            @ApiResponse(responseCode = "500", description = "Internal error or communication failure")
    })
    @PostMapping
    public ResponseEntity<?> createTestOrder(@Valid @RequestBody TestOrderInputDTO dto) {
        try {
            String userId = "anonymous"; 
            TestOrderOutputDTO savedDTO = testOrderService.createTestOrder(dto, userId);

       
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "status", 201,
                    "message", "New test order created successfully",
                    "data", savedDTO)); 

        } catch (ResponseStatusException e) {
     
            return ResponseEntity.status(e.getStatusCode()).body(Map.of(
                "status", e.getStatusCode().value(),
                "message", e.getReason()
            ));

        } catch (RuntimeException e) {
      
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "status", 500,
                "message", "Failed to create test order: " + e.getMessage()
            ));
        }
    }
}