package com.labmanagement.warehouse.controller;


import com.labmanagement.warehouse.dto.*;
import com.labmanagement.warehouse.interfaces.*;
import com.labmanagement.warehouse.model.*;
import com.labmanagement.warehouse.repository.*;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT"
)
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/units")
@Tag(name = "Units", description = "View unit's information")
// @SecurityScheme(
//     name = "bearerAuth",
//     type = SecuritySchemeType.HTTP,
//     scheme = "bearer",
//     bearerFormat = "JWT"
// )
public class UnitController {
       private static record ErrorResponse(String message) {}
        private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }
@Autowired
private UnitInterface unitInterface;

        @GetMapping
    public ResponseEntity<List<UnitOutputDTO>> getAllUnits() {
        List<UnitOutputDTO> units = unitInterface.getAllUnit();
        return ResponseEntity.ok(units);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUnitById(@PathVariable String id) {
        try{
        UnitOutputDTO unit  = unitInterface.getUnitById(id);
        if (unit == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Active Unit not found with code: " + id));
        }

        return ResponseEntity.ok(unit);
        } catch (IllegalArgumentException e) {
            // Catches ID validation errors from ErrorHandler
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch Unit by ID: " + e.getMessage()));
        }
    }
}
