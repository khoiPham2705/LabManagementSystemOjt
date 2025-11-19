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
@RequestMapping("/catalogNumbers")
@Tag(name = "CatalogNumbers", description = "View catalogNumber's information")
// @SecurityScheme(
//     name = "bearerAuth",
//     type = SecuritySchemeType.HTTP,
//     scheme = "bearer",
//     bearerFormat = "JWT"
// )
// @SecurityRequirement(name = "bearerAuth")
public class CatalogNumberController {

       private static record ErrorResponse(String message) {}
        private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }

    @Autowired
    private CatalogNumberInterface catalogNumberInterface;

            @GetMapping
    public ResponseEntity<List<CatalogNumberOutputDTO>> getAllCatalogNumbers() {
        List<CatalogNumberOutputDTO> catalogNumbers = catalogNumberInterface.getAllCatalogNumber();
        return ResponseEntity.ok(catalogNumbers);
    }

        @GetMapping("/{id}")
    public ResponseEntity<?> getCatalogNumberById(@PathVariable String id) {
        try{
        CatalogNumberOutputDTO catalogNumber  = catalogNumberInterface.getCatalogNumberById(id);
        if (catalogNumber == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Active catalogNumber not found with code: " + id));
        }

        return ResponseEntity.ok(catalogNumber);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch catalogNumber by ID: " + e.getMessage()));
        }
    }
    
}
