package com.example.monitoring.controller;

import com.example.monitoring.dto.ApiResponse;
import com.example.monitoring.dto.LogEventResponse;
import com.example.monitoring.dto.PageResponse;
import com.example.monitoring.service.LogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Audit Logs", description = "API endpoints for querying audit logs from Elasticsearch")
public class LogController {
    
    private final LogService logService;
    
    @Operation(
        summary = "Get all audit logs",
        description = "Retrieve all audit logs with pagination. Returns logs sorted by timestamp in descending order."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Logs retrieved successfully",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = PageResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Internal server error"
        )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<LogEventResponse>>> getAllLogs(
        @Parameter(description = "Page number (0-indexed)", example = "0")
        @RequestParam(defaultValue = "0") int page,
        
        @Parameter(description = "Number of logs per page", example = "20")
        @RequestParam(defaultValue = "20") int size
    ) {
        log.info("GET /api/logs - page: {}, size: {}", page, size);
        
        PageResponse<LogEventResponse> logs = logService.searchLogs(null, null, null, page, size);
        
        return ResponseEntity.ok(
            ApiResponse.success(
                HttpStatus.OK.value(),
                "Logs retrieved successfully",
                logs
            )
        );
    }
    
    @Operation(
        summary = "Search audit logs",
        description = "Search audit logs by actorId, action, and/or targetId with pagination. All filters are optional."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Search completed successfully",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = PageResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Internal server error"
        )
    })
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<PageResponse<LogEventResponse>>> searchLogs(
        @Parameter(description = "User ID who performed the action", example = "68ed2b26d6d7046f30d10a7b")
        @RequestParam(required = false) String actorId,
        
        @Parameter(description = "Action type", example = "VIEW_USER_DETAIL")
        @RequestParam(required = false) String action,
        
        @Parameter(description = "Target entity ID", example = "68e475bd8af45d22c42db32d")
        @RequestParam(required = false) String targetId,
        
        @Parameter(description = "Page number (0-indexed)", example = "0")
        @RequestParam(defaultValue = "0") int page,
        
        @Parameter(description = "Number of logs per page", example = "20")
        @RequestParam(defaultValue = "20") int size
    ) {
        log.info("GET /api/logs/search - actorId: {}, action: {}, targetId: {}, page: {}, size: {}", 
            actorId, action, targetId, page, size);
        
        PageResponse<LogEventResponse> logs = logService.searchLogs(actorId, action, targetId, page, size);
        
        return ResponseEntity.ok(
            ApiResponse.success(
                HttpStatus.OK.value(),
                "Search completed successfully",
                logs
            )
        );
    }
    
    @Operation(
        summary = "Get audit log by ID",
        description = "Retrieve a specific audit log by its Elasticsearch document ID."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Log retrieved successfully",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = LogEventResponse.class))
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Log not found"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "500",
            description = "Internal server error"
        )
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LogEventResponse>> getLogById(
        @Parameter(description = "Elasticsearch document ID", example = "AZP8uJQBXxxQwABCDEFG")
        @PathVariable String id
    ) {
        log.info("GET /api/logs/{}", id);
        
        LogEventResponse logEvent = logService.getLogById(id);
        
        if (logEvent == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.<LogEventResponse>error(
                    HttpStatus.NOT_FOUND.value(),
                    "Log not found with id: " + id,
                    null
                ));
        }
        
        return ResponseEntity.ok(
            ApiResponse.success(
                HttpStatus.OK.value(),
                "Log retrieved successfully",
                logEvent
            )
        );
    }
}