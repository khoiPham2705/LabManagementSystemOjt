package com.labmanagement.instrument.service;


import com.labmanagement.instrument.util.GatewayUserUtil;
// import com.labmanagement.instrument.client.IamClient;
import com.labmanagement.instrument.dto.*;
import com.labmanagement.instrument.interfaces.*;
import com.labmanagement.instrument.model.*;
import com.labmanagement.instrument.repository.*;
import com.labmanagement.instrument.util.ErrorHandler;
import com.labmanagement.instrument.util.ReagentValidationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
// import org.springframework.security.core.Authentication;
// import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter; 
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ReagentService implements ReagentInterface {

private static final String DATE_FORMAT = "yyyy-MM-dd";
private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_FORMAT);

// Validation Error Messages

private static final String DATE_FORMAT_ERROR = "Incorrect format, must be " + DATE_FORMAT;
private static final String DATE_FUTURE_ERROR = "Expiration date must be today or in the future";
private static final String NAME_REQUIRED_ERROR = "Reagent name is required";
private static final String VENDOR_ID_REQUIRED_ERROR = "Vendor ID is required";
private static final String DESCRIPTION_REQUIRED_ERROR = "Description is required";
private static final String EXPIRATION_REQUIRED_ERROR = "Expiration date is required";
private static final String NAME_DUPLICATE_ERROR = "Name already exists for this lot Number and manufacturer and catalog number";
private static final String LOT_NUMBER_DUPLICATE_ERROR = "Lot number already exists for this reagent and manufacturer";
private static final String USER_REQUIRED_ERROR = "Authenticated user ID is required";

private static final String DEFAULT_SORT_BY = "createdAt";
private static final String DEFAULT_SORT_DIRECTION = "desc";


@Autowired
private ReagentRepository reagentRepository;

@Autowired
private VendorRepository vendorRepository;

@Autowired
private ManufacturerRepository manufacturerRepository;

@Autowired
private LotNumberRepository lotNumberRepository;

@Autowired
private CatalogNumberRepository catalogNumberRepository;


// @Autowired
// private IamClient iamClient;

//         private UserOutputDTO fetchUserDetails(String userId) {
//     if (StringUtils.hasText(userId)) {
//         try {
//             return iamClient.getUserById(userId); 
//         } catch (RuntimeException e) {
//             System.err.println("Could not fetch user details for ID: " + userId + ". Error: " + e.getMessage());
//         }
//     }
//     return null;
// }
//     private String getAuthenticatedUser() {
//         Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//         if (auth != null && auth.isAuthenticated()) {
//             return auth.getPrincipal().toString();
//         }
//         return null;
//     }

// --- Helper Methods ---

/**
* Generates a new unique sequential reagent code (e.g., REA-0001, REA-0002) 
* based on the count of non-deleted reagents.
*/
private String generateReagentCode() {
// Uses countByDeletedFalse() from the repository
long count = reagentRepository.countByIsDeletedFalse() + 1;
return String.format("REA-%04d", count);
}

    private VendorOutputDTO getActiveVendorDTO(String vendorId) {
        // Assuming VendorRepository has a method to find an active vendor by ID
        return vendorRepository.findById(vendorId)
                .filter(v -> !v.isDeleted())
                .map(this::toVendorDTO)
                .orElse(null); // Return null if vendor is not found or is deleted
    }

    private VendorOutputDTO toVendorDTO(Vendor vendor) {
        return VendorOutputDTO.builder()
                .id(vendor.getId())
                .vendorCode(vendor.getVendorCode())
                .vendorName(vendor.getVendorName())
                .contact(vendor.getContact())
                .build();
    }

    private ManufacturerOutputDTO toManufacturerDTO(Manufacturer manufacturer){
        return ManufacturerOutputDTO.builder()
        .id(manufacturer.getId())
        .manufacturer(manufacturer.getManufacturer())
        .build();

    }

   private ManufacturerOutputDTO getActiveManufacturerDTO(String manufacturerId){
        return manufacturerRepository.findById(manufacturerId)
        .map(this::toManufacturerDTO)
        .orElse(null);
   }

       private LotNumberOutputDTO toLotNumberDTO(LotNumber lotNumber){
        return LotNumberOutputDTO.builder()
        .id(lotNumber.getId())
        .lotNumber(lotNumber.getLotNumber())
        .build();

    }

   private LotNumberOutputDTO getActiveLotDTO(String lotId){
        return lotNumberRepository.findById(lotId)
        .map(this::toLotNumberDTO)
        .orElse(null);
   }

       private CatalogNumberOutputDTO toCatalogDTO(CatalogNumber catalogNumber){
        return CatalogNumberOutputDTO.builder()
        .id(catalogNumber.getId())
        .catalogNumber(catalogNumber.getCatalogNumber())
        .build();

    }

   private CatalogNumberOutputDTO getActiveCatalogDTO(String catalogId){
        return catalogNumberRepository.findById(catalogId)
        .map(this::toCatalogDTO)
        .orElse(null);
   }


/**
* Converts the Reagent Model to its DTO representation.
*/
private ReagentOutputDTO toDTO(Reagent reagent) {
        VendorOutputDTO vendorDto = null;
        CatalogNumberOutputDTO catalogDto = null;
        LotNumberOutputDTO lotDto = null;
        ManufacturerOutputDTO manufacturerDto = null;
        if (StringUtils.hasText(reagent.getVendorId())) {
            vendorDto = getActiveVendorDTO(reagent.getVendorId());
        }
        if(StringUtils.hasText(reagent.getCatalogNumberId())){
          catalogDto = getActiveCatalogDTO(reagent.getCatalogNumberId());
        }
        if(StringUtils.hasText(reagent.getManufacturerId())){
          manufacturerDto = getActiveManufacturerDTO(reagent.getManufacturerId());
        }
        if(StringUtils.hasText(reagent.getLotNumberId())){
          lotDto = getActiveLotDTO(reagent.getLotNumberId());
        }

String expirationDateString = null;
if (reagent.getExpirationDate() != null) {
// Converts LocalDate back to the required String format (YYYY-MM-DD)
expirationDateString = reagent.getExpirationDate().format(DATE_FORMATTER);
}

    // UserOutputDTO createdByDetails = fetchUserDetails(reagent.getCreatedBy());
    // UserOutputDTO updatedByDetails = fetchUserDetails(reagent.getUpdatedBy());
    
String createdByDetails = null;
String updatedByDetails = null;

return ReagentOutputDTO.builder()
.id(reagent.getId())
.name(reagent.getName())
.description(reagent.getDescription())
.catalogNumberId(reagent.getCatalogNumberId())
.catalogNumber(catalogDto)
.manufacturerId(reagent.getManufacturerId())
.manufacturer(manufacturerDto)
.lotNumberId(reagent.getLotNumberId())
.lotNumber(lotDto)
.vendorId(reagent.getVendorId())
.vendor(vendorDto)
.expirationDate(expirationDateString) 
.reagentCode(reagent.getReagentCode()) 
.createdAt(reagent.getCreatedAt())
.updatedAt(reagent.getUpdatedAt())
.createdBy(createdByDetails)
.updatedBy(updatedByDetails)
.build();
}

/**
* Parses the expiration date string and validates it against the future date rule.
* Adds errors to the map if format or future date checks fail.
*/
private LocalDate parseAndValidateExpirationDate(String dateString, Map<String, String> errors, boolean isRequired) {
if (!StringUtils.hasText(dateString)) {
if (isRequired) {
errors.put("expirationDate", EXPIRATION_REQUIRED_ERROR);
}
return null;
}

LocalDate expirationDate = null;
try {
// Parse the string into a LocalDate object
expirationDate = LocalDate.parse(dateString, DATE_FORMATTER);
} catch (DateTimeParseException e) {
errors.put("expirationDate", DATE_FORMAT_ERROR);
return null; // Stop further validation if parsing failed
}

// FutureOrPresent check
if (expirationDate.isBefore(LocalDate.now())) {
errors.put("expirationDate", DATE_FUTURE_ERROR);
}

return expirationDate;
}


/**
* Validation logic for creation (ReagentInputDTO).
*/
private void validateReagentCreation(ReagentInputDTO data, LocalDate parsedExpirationDate, Map<String, String> errors) {

// --- Required Fields Check ---
if (!StringUtils.hasText(data.getName())) {
errors.put("name", NAME_REQUIRED_ERROR);
}
if (!StringUtils.hasText(data.getDescription())) {
errors.put("description", DESCRIPTION_REQUIRED_ERROR);
}
if (!StringUtils.hasText(data.getManufacturerId())) {
errors.put("manufacturerId", "Manufacturer id is required");
} else {
    Optional<Manufacturer> manufacturer  = manufacturerRepository.findById(data.getManufacturerId());
    if (manufacturer.isEmpty()) {
        errors.put("manufacturerId", "Manufacturer id not found in db");
    }
}

// FIX: Added required checks for catalogNumber and lotNumber
if (!StringUtils.hasText(data.getLotNumberId())) {
errors.put("lotNumberId", "Lot number id is required");
} else {
    Optional<LotNumber> lotNumber  = lotNumberRepository.findById(data.getLotNumberId());
    if (lotNumber.isEmpty()) {
        errors.put("lotNumberId", "Lot number id not found in db");
    }
}
if (!StringUtils.hasText(data.getCatalogNumberId())) {
errors.put("catalogNumberId", "Catalog number id is required");
} else {
    Optional<CatalogNumber> catalogNumber  = catalogNumberRepository.findById(data.getCatalogNumberId());
    if (catalogNumber.isEmpty()) {
        errors.put("catalogNumberId", "Catalog number id not found in db");
    }
}

if (!StringUtils.hasText(data.getVendorId())) {
errors.put("vendorId", VENDOR_ID_REQUIRED_ERROR);
} else {
    // Check if the vendor exists and is not deleted
    Optional<Vendor> vendor = vendorRepository.findById(data.getVendorId());
    if (vendor.isEmpty() || vendor.get().isDeleted()) {
        errors.put("vendorId", "Vendor not found in db");
    }
}
// Note: Expiration date required check is handled inside parseAndValidateExpirationDate



String name = data.getName().toLowerCase().trim();
String lotNumber = data.getLotNumberId().trim();
String manufacturer = data.getManufacturerId().trim();
String catalogNumber = data.getCatalogNumberId().trim();

 if (StringUtils.hasText(name) && StringUtils.hasText(manufacturer)
            && StringUtils.hasText(lotNumber) && StringUtils.hasText(catalogNumber)) {

        List<Reagent> duplicateName = reagentRepository
            .findByNameAndManufacturerIdAndLotNumberIdAndCatalogNumberIdAndIsDeletedFalse(
                name, manufacturer, lotNumber, catalogNumber
            );

        if (!duplicateName.isEmpty()) {
            errors.put("name", "Reagent name already exists with the same manufacturer, lot number, and catalog number");
        }
    }
    // --- Check Lot Number duplicate (same reagent name + manufacturer) ---
    if (StringUtils.hasText(lotNumber) && StringUtils.hasText(name) && StringUtils.hasText(manufacturer)) {
        List<Reagent> duplicateLot = reagentRepository
            .findByLotNumberIdAndManufacturerIdAndIsDeletedFalse(lotNumber, manufacturer);

        if (!duplicateLot.isEmpty()) {
            errors.put("lotNumberId", "Lot number is already assigned to another reagent under this manufacturer");
        }
    }

    // ---Check Catalog Number duplicate (same reagent name + manufacturer) ---
    if (StringUtils.hasText(catalogNumber) && StringUtils.hasText(name) && StringUtils.hasText(manufacturer)) {
        List<Reagent> duplicateCatalog = reagentRepository
            .findByCatalogNumberIdAndManufacturerIdAndIsDeletedFalse(catalogNumber, manufacturer);

        if (!duplicateCatalog.isEmpty()) {
            errors.put("catalogNumberId", "Catalog number is already assigned to another reagent under this manufacturer");
        }
    }

}

/**
* Validation logic for update (ReagentUpdateInputDTO).
* Ensures any field that IS provided is either non-empty (for required fields) or meets pattern.
*/
// private void validateReagentUpdate(ReagentUpdateInputDTO data, LocalDate parsedExpirationDate, Map<String, String> errors) {

// if (StringUtils.hasText(data.getCatalogNumber())) {
// validatePatternFields(data.getCatalogNumber(), "catalogNumber", CATALOG_NUMBER_ERROR, errors);
// }

// // Lot Number Check: Only validate pattern if a non-empty string is provided.
// if (StringUtils.hasText(data.getLotNumber())) {
// validatePatternFields(data.getLotNumber(), "lotNumber", LOT_NUMBER_ERROR, errors);
// }


// }

// private void validatePatternFields(String value, String fieldName, String errorMessage, Map<String, String> errors) {
// if (StringUtils.hasText(value) && !value.matches(PATTERN_REGEX)) {
// errors.put(fieldName, errorMessage);
// }
// }


// --- CRUD Methods ---

/**
* Create a new reagent.
*/
@Override
public ReagentOutputDTO createReagent(ReagentInputDTO data) {
Map<String, String> errors = new HashMap<>();

        // String userId = getAuthenticatedUser();
        // if (!StringUtils.hasText(userId)) {
        //     throw new ReagentValidationException("Validation failed", Map.of("createdBy", USER_REQUIRED_ERROR));
        // }
// 1. Parse and Validate Date
LocalDate expirationDate = parseAndValidateExpirationDate(data.getExpirationDate(), errors, true);

// 2. Perform Other Manual Validation
validateReagentCreation(data, expirationDate, errors);



if (!errors.isEmpty()) {
throw new ReagentValidationException("Validation failed", errors);
}

String userId = GatewayUserUtil.getCurrentUserId();
// 4. Create Entity and Save
Reagent newReagent = Reagent.builder()
.name(data.getName())
.description(data.getDescription().trim())
.catalogNumberId(data.getCatalogNumberId())
.manufacturerId(data.getManufacturerId())
.vendorId(data.getVendorId())
.lotNumberId(data.getLotNumberId())
.expirationDate(expirationDate) 
.reagentCode(generateReagentCode()) 
.isDeleted(false)
.createdBy(userId)
.updatedBy(userId)
.build();

Reagent savedReagent = reagentRepository.save(newReagent);
return toDTO(savedReagent);
}

/**
* Get all active (not deleted) reagents.
*/
@Override
public Page<ReagentOutputDTO> getAllReagents() {
    // Default page = 0, size = 10 (you can change this default)
    return searchAndSortReagents(null, DEFAULT_SORT_BY, DEFAULT_SORT_DIRECTION, 0, 10);
}

public Page<ReagentOutputDTO> searchAndSortReagents(String searchTerm, String sortBy, String sortDirection, int page, int size) {
    
    // --- 1. Configure Sorting ---
    String sortField = StringUtils.hasText(sortBy) ? sortBy : DEFAULT_SORT_BY;
    Sort.Direction direction = DEFAULT_SORT_DIRECTION.equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
    Sort sort = Sort.by(direction, sortField);

    var pageable = org.springframework.data.domain.PageRequest.of(page, size, sort);

    Page<Reagent> reagentPage;

    if (StringUtils.hasText(searchTerm)) {
        String searchParam = searchTerm.trim();
        reagentPage = reagentRepository.searchActiveReagents(searchParam, pageable);
    } else {
        reagentPage = reagentRepository.findByIsDeletedFalse(pageable);
    }

    // --- 3. Convert to DTO and Return ---
    return reagentPage.map(this::toDTO);
}

/**
* Get reagent by ID. Returns null if not found or if soft-deleted.
*/
@Override
public ReagentOutputDTO getReagentById(String id) {
ErrorHandler.validateObjectId(id);
// Uses findByIdAndIsDeletedFalse from repository
Optional<Reagent> optionalReagent = reagentRepository.findByIdAndIsDeletedFalse(id); 

return optionalReagent.map(this::toDTO).orElse(null);
}

/**
* Get reagent by unique code. Returns null if not found or if soft-deleted.
*/
@Override
public ReagentOutputDTO getReagentByCode(String code) {
// Uses findByReagentCodeAndIsDeletedFalse from repository
Optional<Reagent> optionalReagent = reagentRepository.findByReagentCodeAndIsDeletedFalse(code); 

return optionalReagent.map(this::toDTO).orElse(null);
}


/**
* Update an existing reagent.
*/
@Override
public ReagentOutputDTO updateReagent(String id, ReagentUpdateInputDTO data) {
ErrorHandler.validateObjectId(id); 
Optional<Reagent> optionalReagent = reagentRepository.findByIdAndIsDeletedFalse(id); 
if (optionalReagent.isEmpty()) return null;

Map<String, String> errors = new HashMap<>();
        // String userId = getAuthenticatedUser();
        // if (!StringUtils.hasText(userId)) {
        //     throw new ReagentValidationException("Validation failed", Map.of("updatedBy", USER_REQUIRED_ERROR));
        // }

    boolean noFieldsProvided =
        !StringUtils.hasText(data.getName()) &&
        !StringUtils.hasText(data.getDescription()) &&
        !StringUtils.hasText(data.getCatalogNumberId()) &&
        !StringUtils.hasText(data.getLotNumberId()) &&
        !StringUtils.hasText(data.getManufacturerId()) &&
        !StringUtils.hasText(data.getExpirationDate()) &&
        !StringUtils.hasText(data.getVendorId());

    if (noFieldsProvided) {
        throw new ReagentValidationException("Validation failed", Map.of("general", "Nothing to update"));
    }

Reagent reagent = optionalReagent.get();

// Store original values before potentially applying updates for duplicate check later
String originalName = reagent.getName();
String originalLotNumber = reagent.getLotNumberId();
String originalManufacturer = reagent.getManufacturerId();
String originalCatalogNumber = reagent.getCatalogNumberId();

// 1. Parse and Validate Date (Not required for update, only validate if present)
LocalDate newExpirationDate = parseAndValidateExpirationDate(data.getExpirationDate(), errors, false);

// 2. Perform Other Structural/Pattern Validation
// validateReagentUpdate(data, newExpirationDate, errors);


// 3. Apply Updates - Only update fields that are explicitly provided (not null/empty) in the DTO

if (StringUtils.hasText(data.getName())) {
reagent.setName(data.getName().trim());
}

if (StringUtils.hasText(data.getDescription())) {
reagent.setDescription(data.getDescription().trim());
}

if (StringUtils.hasText(data.getCatalogNumberId())) {
reagent.setCatalogNumberId(data.getCatalogNumberId().trim());
}

if (StringUtils.hasText(data.getManufacturerId())) {
reagent.setManufacturerId(data.getManufacturerId().trim());
}

if (StringUtils.hasText(data.getLotNumberId())) {
reagent.setLotNumberId(data.getLotNumberId().trim());
}

        // Only update expiration date if text was provided AND no format error was detected
if (StringUtils.hasText(data.getExpirationDate()) && !errors.containsKey("expirationDate")) { 
reagent.setExpirationDate(newExpirationDate);
}

if (StringUtils.hasText(data.getVendorId())){
    reagent.setVendorId(data.getVendorId().trim());
}

// 4. Check for Duplicates if the combination of name and lot number has changed
String currentName = reagent.getName();
String currentLotNumber = reagent.getLotNumberId();
String currentManufacturer = reagent.getManufacturerId();
String currentCatalogNumber = reagent.getCatalogNumberId();

// Safely check if name/lot combination has changed
boolean nameChanged = !Optional.ofNullable(originalName).orElse("").equals(Optional.ofNullable(currentName).orElse("").trim());
boolean lotChanged = !Optional.ofNullable(originalLotNumber).orElse("").equals(Optional.ofNullable(currentLotNumber).orElse("").trim());
boolean manufacturerChanged = !Optional.ofNullable(originalManufacturer).orElse("").equals(Optional.ofNullable(currentManufacturer).orElse("").trim());
boolean catalogChanged = !Optional.ofNullable(originalCatalogNumber).orElse("").equals(Optional.ofNullable(currentCatalogNumber).orElse("").trim());

if (nameChanged || lotChanged || manufacturerChanged || catalogChanged) {
List<Reagent> duplicateName = reagentRepository.findByNameAndManufacturerIdAndLotNumberIdAndCatalogNumberIdAndIdNotAndIsDeletedFalse(
currentName, 
currentManufacturer,
currentLotNumber, 
currentCatalogNumber,
id
);
if (!duplicateName.isEmpty()) {
 errors.put("name", "Reagent name already exists with the same manufacturer, lot number, and catalog number");
}
}

if (lotChanged || manufacturerChanged){
List<Reagent> duplicateLot = reagentRepository.findByLotNumberIdAndManufacturerIdAndIdNotAndIsDeletedFalse(
currentLotNumber, 
currentManufacturer,
id
);
if (!duplicateLot.isEmpty()) {
  errors.put("lotNumberId", "Lot number is already assigned to another reagent under this manufacturer");
}
}

if(catalogChanged || manufacturerChanged){
    List<Reagent> duplicateCatalog = reagentRepository.findByCatalogNumberIdAndManufacturerIdAndIdNotAndIsDeletedFalse(
currentCatalogNumber, 
currentManufacturer,
id
);
if (!duplicateCatalog.isEmpty()) {
  errors.put("catalogNumberId", "Catalog number is already assigned to another reagent under this manufacturer");
}
}

// 5. Final Consolidated Exception Check
if (!errors.isEmpty()) {
throw new ReagentValidationException("Validation failed", errors);
}

// 6. Save the entity
// reagent.setUpdatedBy(userId);
Reagent updatedReagent = reagentRepository.save(reagent);
return toDTO(updatedReagent);
}

/**
* Soft-deletes a reagent by setting the isDeleted flag to true.
*/
@Override
public boolean deleteReagent(String id) {
ErrorHandler.validateObjectId(id);
// Find by ID regardless of deleted status
Optional<Reagent> optionalReagent = reagentRepository.findById(id); 
if (optionalReagent.isEmpty()) return false;

Reagent reagent = optionalReagent.get();

// If it's already deleted, return false (no change made)
if (reagent.isDeleted()) {
return false; 
}

// Perform soft delete
reagent.setDeleted(true);
reagentRepository.save(reagent);
return true;
}

/**
* Get multiple active (non-deleted) reagents by IDs.
*/
@Override
public List<ReagentOutputDTO> getReagentsByIds(List<String> ids) {
ErrorHandler.validateArrayObjectIds(ids, "IDs");
List<Reagent> reagents = reagentRepository.findAllByIdInAndIsDeletedFalse(ids);
return reagents.stream().map(this::toDTO).collect(Collectors.toList());
}
}

