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
@RequestMapping("/lotNumbers")
@Tag(name = "LotNumbers", description = "View lotNumber's information")
// @SecurityScheme(
//     name = "bearerAuth",
//     type = SecuritySchemeType.HTTP,
//     scheme = "bearer",
//     bearerFormat = "JWT"
// )
// @SecurityRequirement(name = "bearerAuth")
public class LotNumberController {
    
   private static record ErrorResponse(String message) {}
        private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }

    @Autowired
    private LotNumberInterface lotNumberInterface;

            @GetMapping
    public ResponseEntity<List<LotNumberOutputDTO>> getAllLotNumbers() {
        List<LotNumberOutputDTO> lotNumbers = lotNumberInterface.getAllLotNumber();
        return ResponseEntity.ok(lotNumbers);
    }

        @GetMapping("/{id}")
    public ResponseEntity<?> getlotNumberById(@PathVariable String id) {
        try{
        LotNumberOutputDTO lotNumber  = lotNumberInterface.getLotNumberById(id);
        if (lotNumber == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Active lotNumber not found with code: " + id));
        }

        return ResponseEntity.ok(lotNumber);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch lotNumber by ID: " + e.getMessage()));
        }
    }

}
