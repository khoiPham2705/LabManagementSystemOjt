package com.labmanagement.testorder.controller;

import com.labmanagement.testorder.service.DataCleanupService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;


@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/cleanup")
@Tag(name = "Clean Up API", description = "API for clean up raw result queue data")
@RequiredArgsConstructor
public class CleanupController {

    private final DataCleanupService dataCleanupService;

   
    @DeleteMapping("/raw-results")
    public ResponseEntity<String> manualCleanup(@RequestParam(defaultValue = "30") int days) {
        
        dataCleanupService.triggerManualCleanup(days);
        
        return ResponseEntity.ok("Manual cleanup started for data older than " + days + " days.");
    }
}