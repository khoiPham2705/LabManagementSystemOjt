package com.labmanagement.instrument.controller;

import com.labmanagement.instrument.dto.*;
import com.labmanagement.instrument.interfaces.*;
import com.labmanagement.instrument.model.*;
import com.labmanagement.instrument.repository.*;

// import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
// import io.swagger.v3.oas.annotations.security.SecurityRequirement;
// import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/manufacturers")
@Tag(name = "Manufacturers", description = "View manufacturer's information")
// @SecurityScheme(
//     name = "bearerAuth",
//     type = SecuritySchemeType.HTTP,
//     scheme = "bearer",
//     bearerFormat = "JWT"
// )
// @SecurityRequirement(name = "bearerAuth")
public class ManufacturerController {
    
   private static record ErrorResponse(String message) {}
        private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }

    @Autowired
    private ManufacturerInterface manufacturerInterface;

        @GetMapping
    public ResponseEntity<List<ManufacturerOutputDTO>> getAllManufacturers() {
        List<ManufacturerOutputDTO> manufacturers = manufacturerInterface.getAllManufacturer();
        return ResponseEntity.ok(manufacturers);
    }

        @GetMapping("/{id}")
    public ResponseEntity<?> getManufacturerById(@PathVariable String id) {
        try{
        ManufacturerOutputDTO manufacturer  = manufacturerInterface.getManufacturerById(id);
        if (manufacturer == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Active manufacturer not found with code: " + id));
        }

        return ResponseEntity.ok(manufacturer);
        } catch (IllegalArgumentException e) {
            // Catches ID validation errors from ErrorHandler
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch manufacturer by ID: " + e.getMessage()));
        }
    }



}
