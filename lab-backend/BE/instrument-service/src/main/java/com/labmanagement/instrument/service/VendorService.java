package com.labmanagement.instrument.service;

import com.labmanagement.instrument.dto.VendorInputDTO;
import com.labmanagement.instrument.dto.VendorOutputDTO;
import com.labmanagement.instrument.dto.VendorUpdateInputDTO;
import com.labmanagement.instrument.interfaces.VendorInterface;
import com.labmanagement.instrument.model.Vendor;
import com.labmanagement.instrument.repository.VendorRepository;
import com.labmanagement.instrument.util.ErrorHandler;
import com.labmanagement.instrument.util.VendorValidationException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service implementation for managing Vendor entities.
 */
@Service
public class VendorService implements VendorInterface {

    // Define validation constants
    private static final int MAX_VENDOR_NAME_SIZE = 100;
    private static final int MAX_CONTACT_SIZE = 255;
    
    // NEW: Pattern for 10 decimal digits (e.g., phone number)
    private static final String DECIMAL_10_PATTERN_REGEX = "^\\d{10}$";
    
    // Error Messages
    private static final String VENDOR_NAME_REQUIRED = "Vendor Name is required";
    private static final String CONTACT_REQUIRED = "Contact is required";
    private static final String VENDOR_NAME_SIZE_ERROR = "Vendor Name cannot exceed " + MAX_VENDOR_NAME_SIZE + " characters";
    private static final String CONTACT_SIZE_ERROR = "Contact information cannot exceed " + MAX_CONTACT_SIZE + " characters";
    private static final String CONTACT_PATTERN_ERROR = "Contact must be exactly 10 decimal digits";
    private static final String VENDOR_NAME_DUPLICATE = "A vendor with this name already exists.";
    private static final String CONTACT_DUPLICATE = "This contact number is already registered.";

    @Autowired
    private VendorRepository vendorRepository;

    private String generateVendorCode() {
        // Uses countByDeletedFalse() from the repository
        long count = vendorRepository.countByIsDeletedFalse() + 1;
        return String.format("VE-%04d", count);
    }

    /**
     * Maps the internal Model to the external Output DTO.
     */
    private VendorOutputDTO toDTO(Vendor vendor) {
        return VendorOutputDTO.builder()
                .id(vendor.getId())
                .vendorCode(vendor.getVendorCode())
                .vendorName(vendor.getVendorName())
                .contact(vendor.getContact())
                .build();
    }
    
    // --- Validation Helper Methods ---
    
    /**
     * Internal method to perform all validation for VendorInputDTO (Creation).
     */
    private void validateVendorCreation(VendorInputDTO inputDTO, Map<String, String> errors) {
        // Normalize
        String name = StringUtils.hasText(inputDTO.getVendorName()) ? inputDTO.getVendorName().trim() : null;
        String contact = StringUtils.hasText(inputDTO.getContact()) ? inputDTO.getContact().trim() : null;

        // 1. Check required fields
        if (!StringUtils.hasText(name)) {
            errors.put("vendorName", VENDOR_NAME_REQUIRED);
        }
        if (!StringUtils.hasText(contact)) {
            errors.put("contact", CONTACT_REQUIRED);
        }

        // 2. Check size constraints
        if (StringUtils.hasText(name) && name.length() > MAX_VENDOR_NAME_SIZE) {
            errors.put("vendorName", VENDOR_NAME_SIZE_ERROR);
        }
        if (StringUtils.hasText(contact) && contact.length() > MAX_CONTACT_SIZE) {
            errors.put("contact", CONTACT_SIZE_ERROR);
        }
        
        // 3. NEW: Pattern constraint for contact
        if (StringUtils.hasText(contact) && !errors.containsKey("contact") && !contact.matches(DECIMAL_10_PATTERN_REGEX)) {
            errors.put("contact", CONTACT_PATTERN_ERROR);
        }
    }
    
    /**
     * Internal method to perform pattern and size validation for VendorUpdateInputDTO.
     */
    private void validateVendorUpdate(VendorUpdateInputDTO updateDTO, Map<String, String> errors) {
        
        if (StringUtils.hasText(updateDTO.getVendorName())) {
            String name = updateDTO.getVendorName().trim();
            if (name.length() > MAX_VENDOR_NAME_SIZE) {
                errors.put("vendorName", VENDOR_NAME_SIZE_ERROR);
            }
        }
        
        if (StringUtils.hasText(updateDTO.getContact())) {
            String contact = updateDTO.getContact().trim();
            if (contact.length() > MAX_CONTACT_SIZE) {
                errors.put("contact", CONTACT_SIZE_ERROR);
            }
            
            // NEW: Pattern constraint for contact
            if (!errors.containsKey("contact") && !contact.matches(DECIMAL_10_PATTERN_REGEX)) {
                errors.put("contact", CONTACT_PATTERN_ERROR);
            }
        }
    }
    
    // --- CRUD Methods ---
    
    @Override
    public VendorOutputDTO createVendor(VendorInputDTO inputDTO) {
        Map<String, String> errors = new HashMap<>();
        
        // 1. Run all structural validation checks
        validateVendorCreation(inputDTO, errors);
        
        // Normalize fields for uniqueness check and saving
        String normalizedName = inputDTO.getVendorName().trim();
        String normalizedContact = inputDTO.getContact().trim();

        // 2. Check for Duplicates (Business Validation)
        if (!errors.containsKey("vendorName")) {
            Optional<Vendor> duplicateName = vendorRepository.findByVendorNameAndIsDeletedFalse(normalizedName);
            if (duplicateName.isPresent()) {
                errors.put("vendorName", VENDOR_NAME_DUPLICATE);
            }
        }
        
        // NEW: Check for duplicate Contact
        if (!errors.containsKey("contact")) {
            Optional<Vendor> duplicateContact = vendorRepository.findByContactAndIsDeletedFalse(normalizedContact);
            if (duplicateContact.isPresent()) {
                errors.put("contact", CONTACT_DUPLICATE);
            }
        }

        if (!errors.isEmpty()) {
            throw new VendorValidationException("Vendor creation failed due to validation errors.", errors);
        }

        // 3. Map DTO to Model
        Vendor vendor = Vendor.builder()
                .vendorCode(generateVendorCode()) 
                .vendorName(normalizedName)
                .contact(normalizedContact)
                .createdAt(new Date())
                .updatedAt(new Date())
                .isDeleted(false) // Assuming it's set in the model, but safe to include
                .build();

        // 4. Save and return
        Vendor savedVendor = vendorRepository.save(vendor);
        return toDTO(savedVendor);
    }

    @Override
    public VendorOutputDTO updateVendor(String id, VendorUpdateInputDTO updateDTO) {
        ErrorHandler.validateObjectId(id);

        Vendor vendor = vendorRepository.findById(id)
                .filter(v -> !v.isDeleted())
                .orElse(null);
        if (vendor == null) {
            // Using a more specific exception is recommended here (e.g., ResourceNotFoundException)
            throw new RuntimeException("Active vendor not found with ID: " + id);
        }
        
        Map<String, String> errors = new HashMap<>();

        // 1. Run structural validation checks
        validateVendorUpdate(updateDTO, errors);

        // Store original values for comparison
        String originalName = vendor.getVendorName();
        String originalContact = vendor.getContact();
        
        String newName = null;
        String newContact = null;

        // 2. Apply updates (only if provided and passed structural validation)
        if (StringUtils.hasText(updateDTO.getVendorName()) && !errors.containsKey("vendorName")) {
             newName = updateDTO.getVendorName().trim();
             vendor.setVendorName(newName);
        } else {
            newName = originalName; // Retain current value for duplicate check
        }
        
        if (StringUtils.hasText(updateDTO.getContact()) && !errors.containsKey("contact")) {
             newContact = updateDTO.getContact().trim();
             vendor.setContact(newContact);
        } else {
            newContact = originalContact; // Retain current value for duplicate check
        }
        
        // 3. Check for Duplicates (Business Validation)
        
        // Check Name duplication if the name was changed
        if (!newName.equals(originalName)) {
            Optional<Vendor> duplicateName = vendorRepository.findByVendorNameAndIdNotAndIsDeletedFalse(
                newName, id
            );
            if (duplicateName.isPresent()) {
                errors.put("vendorName", VENDOR_NAME_DUPLICATE);
            }
        }
        
        // NEW: Check Contact duplication if the contact was changed
        if (!newContact.equals(originalContact) && !errors.containsKey("contact")) {
             Optional<Vendor> duplicateContact = vendorRepository.findByContactAndIdNotAndIsDeletedFalse(
                newContact, id
            );
            if (duplicateContact.isPresent()) {
                errors.put("contact", CONTACT_DUPLICATE);
            }
        }
        
        if (!errors.isEmpty()) {
            throw new VendorValidationException("Vendor update failed due to validation errors.", errors);
        }

        // 4. Set audit fields
        vendor.setUpdatedAt(new Date());

        // 5. Save and return
        Vendor updatedVendor = vendorRepository.save(vendor);
        return toDTO(updatedVendor);
    }
    
    @Override
    public boolean deleteVendor(String id) {
        ErrorHandler.validateObjectId(id);

        Optional<Vendor> optionalVendor = vendorRepository.findById(id);
        if (optionalVendor.isEmpty()) return false;

        Vendor vendor = optionalVendor.get();
        if (vendor.isDeleted()) return false;

        // Perform soft delete
        vendor.setDeleted(true);
        vendorRepository.save(vendor);
        return true;
    }

    @Override
    public VendorOutputDTO getVendorById(String id) {
        ErrorHandler.validateObjectId(id);
        // Uses findByIdAndIsDeletedFalse (assuming the repository has this method or similar filter)
        Vendor vendor = vendorRepository.findById(id)
                .filter(v -> !v.isDeleted()) 
                .orElseThrow(() -> new RuntimeException("Active vendor not found with ID: " + id));
        return toDTO(vendor);
    }
    
    @Override
    public VendorOutputDTO getVendorByVendorCode(String VendorCode) {
        if (!StringUtils.hasText(VendorCode)) {
            throw new IllegalArgumentException("Vendor ID cannot be empty.");
        }
        // Uses findByVendorCodeAndIsDeletedFalse (assuming the repository has this method)
        Vendor vendor = vendorRepository.findByVendorCodeAndIsDeletedFalse(VendorCode.toUpperCase())
                .orElseThrow(() -> new RuntimeException("Active vendor not found with Vendor ID: " + VendorCode));
        return toDTO(vendor);
    }

    @Override
    public List<VendorOutputDTO> getAllVendors() {
        // Uses findByIsDeletedFalse (assuming the repository has this method)
        return vendorRepository.findByIsDeletedFalse().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}