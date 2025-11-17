package com.labmanagement.instrument.controller;

import com.labmanagement.instrument.dto.VendorInputDTO;
import com.labmanagement.instrument.dto.VendorOutputDTO;
import com.labmanagement.instrument.dto.VendorUpdateInputDTO;
import com.labmanagement.instrument.util.VendorValidationException;

// import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
// import io.swagger.v3.oas.annotations.security.SecurityRequirement;
// import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.tags.Tag;

import com.labmanagement.instrument.interfaces.VendorInterface;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/vendors")
@Tag(name = "Vendors", description = "View vendor's information")
// @SecurityScheme(
//     name = "bearerAuth",
//     type = SecuritySchemeType.HTTP,
//     scheme = "bearer",
//     bearerFormat = "JWT"
// )
// @SecurityRequirement(name = "bearerAuth")
public class VendorController {

    @Autowired
    private VendorInterface vendorService;

        private static record ErrorResponse(String message) {}
    private static record SuccessResponse(String message) {}
    // Custom record for validation errors (matches requested format)
    private static record StructuredErrorResponse(String message, Map<String, String> error) {}

        private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }
    
    private SuccessResponse success(String msg) {
        return new SuccessResponse(msg);
    }

    // --- Validation Exception Handlers ---

    /**
     * Handles custom service-level validation errors.
     * Returns the exact desired structured error format.
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(VendorValidationException.class)
    public StructuredErrorResponse handleReagentValidationExceptions(VendorValidationException ex) {
        // Returns the message and the map of field errors from the exception
        return new StructuredErrorResponse(ex.getMessage(), ex.getErrors());
    }

    /**
     * Handles JSON parsing errors, primarily for incorrect date formats or invalid types.
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ErrorResponse handleJsonParsingExceptions(HttpMessageNotReadableException ex) {
        Throwable rootCause = ex.getRootCause();
        String rootMsg = rootCause != null ? rootCause.getMessage() : null;

                String messageToCheck = rootMsg != null ? rootMsg : ex.getMessage();
        
        if (messageToCheck != null && messageToCheck.contains("Unexpected token")) {
             return error("Malformed JSON. Please ensure all string values (like Lot Number) are enclosed in quotes.");
        }
        // Fallback for general JSON structure error
        return error("Invalid request body. Please check the format and types of all fields.");
    }

    // @PostMapping
    // public ResponseEntity<?> createVendor(@RequestBody VendorInputDTO inputDTO) {
    //     try{
    //     VendorOutputDTO createdVendor = vendorService.createVendor(inputDTO);
    //     return ResponseEntity.status(HttpStatus.CREATED).body(createdVendor);
    //     }catch (VendorValidationException e) {
    //         throw e; 
    //     } catch (Exception e) {
    //         return ResponseEntity.internalServerError().body(error("Failed to create vendor: " + e.getMessage()));
    //     }
    // }


    @GetMapping
    public ResponseEntity<List<VendorOutputDTO>> getAllVendors() {
        List<VendorOutputDTO> vendors = vendorService.getAllVendors();
        return ResponseEntity.ok(vendors);
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> getVendorById(@PathVariable String id) {
        try{
        VendorOutputDTO vendor = vendorService.getVendorById(id);
        if (vendor == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Active vendor not found with code: " + id));
        }

        return ResponseEntity.ok(vendor);
        } catch (IllegalArgumentException e) {
            // Catches ID validation errors from ErrorHandler
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch vendor by ID: " + e.getMessage()));
        }
    }


    @GetMapping("/by-vendor-code/{vendorCode}")
    public ResponseEntity<?> getVendorByvendorCode(@PathVariable String vendorCode) {
        try{
        VendorOutputDTO vendor = vendorService.getVendorByVendorCode(vendorCode);
             if (vendor == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Active vendor not found with code: " + vendorCode));
            }
        return ResponseEntity.ok(vendor);
        } catch (IllegalArgumentException e) {
            // Catches ID validation errors from ErrorHandler
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }
        catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch vendor by code: " + e.getMessage()));
        }
    }


    // @PatchMapping("/{id}")
    // public ResponseEntity<?> updateVendor(@PathVariable String id, @RequestBody VendorUpdateInputDTO updateDTO) {
    //     try{
    //     VendorOutputDTO updatedVendor = vendorService.updateVendor(id, updateDTO);
    //     if (updatedVendor == null) {
    //             return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Active vendor not found with code: " + id));
    //     }
    //     return ResponseEntity.ok(updatedVendor);
    //     } catch (IllegalArgumentException e) {
    //         return ResponseEntity.badRequest().body(error(e.getMessage()));
    //     } catch (VendorValidationException e) {

    //         throw e; 
    //     } catch (Exception e) {
    //         return ResponseEntity.internalServerError().body(error("Failed to update vendor: " + e.getMessage()));
    //     }
    // }

    // @DeleteMapping("/{id}")
    // public ResponseEntity<?> deleteVendor(@PathVariable String id) {
    //     try{
    //     boolean deleted = vendorService.deleteVendor(id);
    //         if (!deleted)
    //             return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Vendor not found with ID: " + id + ", or it was already deleted."));
            
    //         return ResponseEntity.ok(success("Vendor successfully soft-deleted."));
    //     } catch (IllegalArgumentException e) {
    //         return ResponseEntity.badRequest().body(error(e.getMessage()));
    //     } catch (Exception e) {
    //         return ResponseEntity.internalServerError().body(error("Failed to soft delete vendor: " + e.getMessage()));
    //     }
    // }
}
