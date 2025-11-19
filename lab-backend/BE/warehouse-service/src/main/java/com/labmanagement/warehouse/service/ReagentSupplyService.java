package com.labmanagement.warehouse.service;


import com.labmanagement.warehouse.util.GatewayUserUtil;
// import com.labmanagement.warehouse.client.IamClient;
import com.labmanagement.warehouse.client.InstrumentClient;
import com.labmanagement.warehouse.dto.*;
import com.labmanagement.warehouse.util.ReagentSupplyValidationException;
import com.labmanagement.warehouse.interfaces.*;
import com.labmanagement.warehouse.model.*;
import com.labmanagement.warehouse.repository.*;
import com.labmanagement.warehouse.util.NoMatchingReagentSupplyException;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.util.StringUtils;
import org.springframework.data.domain.Sort;
// import org.springframework.security.core.Authentication;
// import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.regex.Pattern;
import java.util.Map;
import java.util.Optional;

@Service
public class ReagentSupplyService implements ReagentSupplyInterface {

    @Autowired
    private ReagentSupplyRepository reagentSupplyRepository;

    @Autowired
    private InstrumentClient instrumentClient;

    @Autowired
    private UnitRepository unitRepository;

    @Autowired
    private PurchaseOrderRepository purchaseOrderRepository;

    // @Autowired
    // private IamClient iamClient;

    private static final Pattern REAGENT_ID_PATTERN = Pattern.compile("^[0-9a-fA-F]{24}$");
    // private static final List<String> VALID_UNITS = List.of("µL", "ml");
        private static final Pattern USER_ID_PATTERN = Pattern.compile("^[0-9a-fA-F]{24}$");

    private static final String REAGENT_REQUIRED_ERROR = "Reagent's Id is required.";
    private static final String PO_REQUIRED_ERROR = "PO's number id is required.";
    private static final String Quantity_REQUIRED_ERROR = "Quantity is required.";
    private static final String UOM_REQUIRED_ERROR = "Unit id is required.";
    private static final String STORAGELOCATION_REQUIRED_ERROR = "Storage's location is required.";
    private static final String USERID_REQUIRED_ERROR = "User's id is required.";
    private static final String INVALID_REAGENT_ID = "Instrument Reagent ID must be a valid 24-character hex ID.";
    private static final String INVALID_USER_ID = "User ID must be a valid 24-character hex ID.";
    private static final String INVALID_PO_NUMBER = "Purchase Order number must be in the format 'PO-YYYY-####', e.g., PO-2025-0001.";
    private static final String INVALID_QUANTITY = "Quantity must be a positive decimal number greater than 0.";
    private static final String QUANTITY_INVALID_FORMAT = "Quantity must be a number";
    // private static final String INVALID_UNIT_OF_MEASURE = "Unit of measure must be one of: " + String.join(", ", VALID_UNITS) + ".";
    private static final String PO_DUPLICATE_ERROR = "PO's number is already exist.";
    private static final String USER_REQUIRED_ERROR = "Authenticated user ID is required";
    private static final String DEFAULT_SORT_BY = "createdAt";
    private static final String DEFAULT_SORT_DIRECTION = "desc";

//      private UserOutputDTO fetchUserDetails(String userId) {
//     if (StringUtils.hasText(userId)) {
//         try {
//             return iamClient.getUserById(userId);
//         } catch (RuntimeException e) {
//             System.err.println("Could not fetch user details for ID: " + userId + ". Error: " + e.getMessage());
//         }
//     }
//     return null;
// }

       private PurchaseOrderOuputDTO toPODTO(PurchaseOrder po){
        return PurchaseOrderOuputDTO.builder()
        .id(po.getId())
        .purchaseOrder(po.getPurchaseOrder())
        .build();

    }

   private PurchaseOrderOuputDTO getActivePODTO(String poId){
        return purchaseOrderRepository.findById(poId)
        .map(this::toPODTO)
        .orElse(null);
   }

          private UnitOutputDTO toUnitDTO(Unit unit){
        return UnitOutputDTO.builder()
        .id(unit.getId())
        .unit(unit.getUnit())
        .build();

    }

   private UnitOutputDTO getActiveUnitDTO(String unitId){
        return unitRepository.findById(unitId)
        .map(this::toUnitDTO)
        .orElse(null);
   }


    private void validateReagentSupplyInput(ReagentSupplyInputDTO dto, Map<String, String> errors) {
        
        if (!StringUtils.hasText(dto.getReagentId())) { errors.put("reagentId", REAGENT_REQUIRED_ERROR); }
        if (!StringUtils.hasText(dto.getPurchaseOrderNumberId())) { errors.put("purchaseOrderNumber", PO_REQUIRED_ERROR); }
         else {
    Optional<PurchaseOrder> po  = purchaseOrderRepository.findById(dto.getPurchaseOrderNumberId());
    if (po.isEmpty()) {
        errors.put("purchaseOrderId", "PO id not found in db");
    }
}
        
        if (!StringUtils.hasText(dto.getUnitOfMeasureId())) { 
            errors.put("unitOfMeasureId", UOM_REQUIRED_ERROR); 
        }          else {
    Optional<Unit> unit  = unitRepository.findById(dto.getUnitOfMeasureId());
    if (unit.isEmpty()) {
        errors.put("UnitId", "Unit id not found in db");
    }
}
        // else if (!VALID_UNITS.contains(dto.getUnitOfMeasure().toLowerCase())) {
        //     errors.put("unitOfMeasure", INVALID_UNIT_OF_MEASURE);
        // }

        if (!StringUtils.hasText(dto.getInitialStorageLocation())) { errors.put("initialStorageLocation", STORAGELOCATION_REQUIRED_ERROR); }
        // if (!StringUtils.hasText(dto.getReceivedByUserId())) { errors.put("receivedByUserId", USERID_REQUIRED_ERROR); }

        if (!StringUtils.hasText(dto.getQuantityReceived())) {
            errors.put("quantityReceived", Quantity_REQUIRED_ERROR);
        } else {
            try {
                BigDecimal quantity = new BigDecimal(dto.getQuantityReceived());
                
                if (quantity.compareTo(BigDecimal.ZERO) <= 0) {
                    errors.put("quantityReceived", INVALID_QUANTITY);
                }
            } catch (NumberFormatException e) {
                errors.put("quantityReceived", QUANTITY_INVALID_FORMAT);
            }
        }
        
        if (StringUtils.hasText(dto.getReagentId()) && !REAGENT_ID_PATTERN.matcher(dto.getReagentId()).matches()) {
            errors.put("reagentId", INVALID_REAGENT_ID);
        }
        // if(StringUtils.hasText(dto.getReceivedByUserId()) && !USER_ID_PATTERN.matcher(dto.getReceivedByUserId()).matches()){
        //     errors.put("receivedByUserId", INVALID_USER_ID );
        // }

        String po = dto.getPurchaseOrderNumberId().trim();
    if (StringUtils.hasText(po)) {
        Optional<ReagentSupplyHistory> duplicatePO = reagentSupplyRepository
            .findByPurchaseOrderNumberId(po);

        if (!duplicatePO.isEmpty()) {
            errors.put("purchaseOrderId", "PO is already exist");
        }
    }


    ReagentResponseDTO reagentData = null;
    try {
        reagentData = instrumentClient.getReagentById(dto.getReagentId());
    } catch (RuntimeException e) {
        errors.put("reagentId", "Failed to connect to Instrument Service: " + e.getMessage());
    }

    if (reagentData == null) {
        errors.put("reagentId", "Reagent not found in Instrument Service: " + dto.getReagentId());
    }

    // UserOutputDTO receivedByUser = null;
    // try {
    //     receivedByUser = fetchUserDetails(dto.getReceivedByUserId());
    // } catch (RuntimeException e) {
    //     errors.put("receivedByUserId", "Failed to connect to IAM Service: " + e.getMessage());
    // }

    // if (receivedByUser == null) {
    //     errors.put("receivedByUserId", "User not found in IAM Service: " + dto.getReceivedByUserId());
    // }

    // If any of the existence checks failed, stop here
    if (!errors.isEmpty()) {
        throw new ReagentSupplyValidationException("Validation failed", errors);
    }
    }



    // private String getAuthenticatedUser() {
    //     Authentication auth = SecurityContextHolder.getContext().getAuthentication();
    //     if (auth != null && auth.isAuthenticated()) {
    //         return auth.getPrincipal().toString();
    //     }
    //     return null;
    // }
    /**
     * Logs a new reagent shipment receipt and creates an immutable history record.
     */
    @Override
    public ReagentSupplyOutputDTO logNewSupplyReceipt(ReagentSupplyInputDTO dto) {
        Map<String, String> errors = new HashMap<>();
        validateReagentSupplyInput(dto, errors);

        // Fetch reagent metadata from Instrument Service
        //  String userId = getAuthenticatedUser();
        // if (!StringUtils.hasText(userId)) {
        //     // Use 'createdBy' as the field name for the error key
        //     throw new ReagentSupplyValidationException("Validation failed", Map.of("createdBy", USER_REQUIRED_ERROR));
        // }
        ReagentResponseDTO reagentData = instrumentClient.getReagentById(dto.getReagentId());
        if (reagentData == null) {
            throw new RuntimeException("Reagent not found in Instrument Service: " + dto.getReagentId());
        }
        String vendorId = reagentData.getVendorId();
        VendorResponseDTO vendorData = instrumentClient.getVendorById(vendorId);

        String catalogId = reagentData.getCatalogNumberId();
        CatalogNumberResponseDTO catalogData = instrumentClient.getCatalogById(catalogId);

        String lotId = reagentData.getLotNumberId();
        LotNumberResponseDTO lotData = instrumentClient.getLotById(lotId);

        String manufacturerId = reagentData.getManufacturerId();
        ManufacturerResponseDTO manufacturerData = instrumentClient.getManufacturerById(manufacturerId);



         Double parsedQuantity;
         parsedQuantity = Double.parseDouble(dto.getQuantityReceived());

Optional<Unit> unitOptional = unitRepository.findById(dto.getUnitOfMeasureId());
        Unit unit = unitOptional.orElseThrow(() -> new RuntimeException("Unit not found: " + dto.getUnitOfMeasureId()));

        String userId = GatewayUserUtil.getCurrentUserId();
        // Map input DTO to entity
        ReagentSupplyHistory entity = new ReagentSupplyHistory();
        entity.setReagentId(dto.getReagentId());
        entity.setPurchaseOrderNumberId(dto.getPurchaseOrderNumberId());
        entity.setQuantityReceived(parsedQuantity);
        entity.setUnitOfMeasureId(dto.getUnitOfMeasureId());
        entity.setUnit(unit.getUnit());
        entity.setInitialStorageLocation(dto.getInitialStorageLocation());
        entity.setReceivedByUserId(userId);//dto.getReceivedByUserId()
        entity.setReceiptDate(new Date()); // current timestamp
        entity.setStatus("Received"); // default initial status
        entity.setCreatedBy(userId);

        entity.setVendorId(vendorData.getId());
        entity.setVendorCode(vendorData.getVendorCode());
        entity.setVendorName(vendorData.getVendorName()); 
        entity.setContact(vendorData.getContact());

        // Enrich entity with reagent metadata (snapshot from Instrument Service)
        entity.setReagentCode(reagentData.getReagentCode());
        entity.setName(reagentData.getName());
        entity.setCatalogNumberId(catalogData.getId());
        entity.setCatalogNumber(catalogData.getCatalogNumber());
        entity.setLotNumberId(lotData.getId());
        entity.setLotNumber(lotData.getLotNumber());
        entity.setManufacturerId(manufacturerData.getId());
        entity.setManufacturer(manufacturerData.getManufacturer());
        entity.setExpirationDate(reagentData.getExpirationDate());

        // Save to MongoDB
        ReagentSupplyHistory saved = reagentSupplyRepository.save(entity);

        // Map back to output DTO
        return mapToOutputDTO(saved);
    }

    /**
     * Retrieves filtered reagent supply history records.
     */
    @Override
public Page<ReagentSupplyOutputDTO> getSupplyHistory(
    String searchTerm,
    int page, 
    int size, 
    String sortBy, 
    String sortDirection
) {
    
     // --- 1. Prepare Search Term ---
        // If searchTerm is null or empty, use an empty string. The MongoDB $regex will match all records.
        final String search = StringUtils.hasText(searchTerm) ? searchTerm : "";
    
    // --- 2. Configure Paging and Sorting ---
    final String sortField = StringUtils.hasText(sortBy) ? sortBy : DEFAULT_SORT_BY;
    final Sort.Direction direction = DEFAULT_SORT_DIRECTION.equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
    final Sort sort = Sort.by(direction, sortField);
    final var pageable = org.springframework.data.domain.PageRequest.of(page, size, sort);

    // --- 3. Define Query Parameters (REMOVED REDUNDANT DECLARATION) ---
        Page<ReagentSupplyHistory> pagedResults = reagentSupplyRepository
            .findBySearchTerm(search, pageable);
        
        if (pagedResults.isEmpty()) {
            throw new NoMatchingReagentSupplyException("No matching supply logs found.");
        }

    // --- 4. No-Filter Case (FIXED TO RETURN PAGE) ---
  
        List<ReagentSupplyOutputDTO> dtoList = pagedResults.getContent().stream()
            .map(this::mapToOutputDTO)
            .collect(Collectors.toList());

       return new PageImpl<>(dtoList, pageable, pagedResults.getTotalElements());
    }


    @Override
    public ReagentSupplyOutputDTO getSupplyById(String id) {
        ReagentSupplyHistory record = reagentSupplyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reagent supply record not found: " + id));
        return mapToOutputDTO(record);
    }

    /**
     * Maps entity -> DTO for external API response.
     */
    private ReagentSupplyOutputDTO mapToOutputDTO(ReagentSupplyHistory entity) {
        String userId = GatewayUserUtil.getCurrentUserId();
        PurchaseOrderOuputDTO poDTO = null;
        UnitOutputDTO unitDTO = null;
       if(StringUtils.hasText(entity.getPurchaseOrderNumberId())){
          poDTO = getActivePODTO(entity.getPurchaseOrderNumberId());
        }
        if(StringUtils.hasText(entity.getUnitOfMeasureId())){
          unitDTO = getActiveUnitDTO(entity.getUnitOfMeasureId());
        }
        return ReagentSupplyOutputDTO.builder()
                .id(entity.getId())
                .reagentId(entity.getReagentId())
                .reagentCode(entity.getReagentCode())
                .name(entity.getName())
                .catalogNumber(entity.getCatalogNumber())
                .manufacturer(entity.getManufacturer())
                .lotNumber(entity.getLotNumber())
                .expirationDate(entity.getExpirationDate())
                .purchaseOrderNumberId(entity.getPurchaseOrderNumberId())
                .purchaseOrderNumber(poDTO)
                .vendorCode(entity.getVendorCode())
                .vendorName(entity.getVendorName())
                .contact(entity.getContact())
                .quantityReceived(entity.getQuantityReceived())
                .unitOfMeasureId(entity.getUnitOfMeasureId())
                .unitOfMeasure(unitDTO)
                .receiptDate(entity.getReceiptDate())
                .receivedByUserId(userId)//fetchUserDetails(entity.getReceivedByUserId()) 
                .initialStorageLocation(entity.getInitialStorageLocation())
                .status(entity.getStatus())
                .catalogNumberId(entity.getCatalogNumberId())
                .lotNumberId(entity.getLotNumberId())
                .manufacturerId(entity.getManufacturerId())
                .vendorId(entity.getVendorId()) 
                .createdBy(userId)//fetchUserDetails(entity.getCreatedBy())
                .build();
    }
}

