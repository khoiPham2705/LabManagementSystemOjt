package com.labmanagement.warehouse.service;


import com.labmanagement.warehouse.util.GatewayUserUtil;
import com.labmanagement.warehouse.dto.*;
import com.labmanagement.warehouse.client.*;
import com.labmanagement.warehouse.interfaces.*;
import com.labmanagement.warehouse.model.*;
import com.labmanagement.warehouse.repository.*;
import com.labmanagement.warehouse.util.ErrorHandler;
import com.labmanagement.warehouse.util.ReagentUsageValidationException;
import com.labmanagement.warehouse.util.UnitConverter;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.*;
import org.springframework.http.*;

import lombok.extern.slf4j.*;
import java.util.Date;
import java.util.List;

import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
public class ReagentUsageService implements ReagentUsageInterface{

    private static final String RESULT_ID_REQUIRED = "Result id is required";
    private static final String DEFAULT_SORT_BY = "createdAt";
    private static final String DEFAULT_SORT_DIRECTION = "desc";
@Autowired
private ReagentUsageRepository reagentUsageRepository;


@Autowired
private ReagentSupplyRepository reagentSupplyRepository;

@Autowired
private TestOrderClient testOrderClient;

private record LatestStockInfo(Double quantity, String unitOfMeasure) {}

private ReagentUsageOutputDTO toDTO(ReagentUsageHistory entity){
String userId = GatewayUserUtil.getCurrentUserId();
return ReagentUsageOutputDTO.builder()
   .id(entity.getId())
   .reagentLot(entity.getReagentLot())
   .reagentName(entity.getReagentName())
   .quantityUsed(entity.getQuantityUsed())
   .unitOfMeasure(entity.getUnitOfMeasure())
   .resultId(entity.getResultId())
   .resultCode(entity.getResultCode())
   .orderCode(entity.getOrderCode())
   .testType(entity.getTestType())
   .processedAt(entity.getProcessedAt())
   .remainQuantity(0.0)
   .createdBy(userId)
   .build();

}

// private LatestStockInfo getLatestStockInfoForLot(String lotNumber){
// Optional<ReagentUsageHistory> latestUsage = reagentUsageRepository.findFirstByReagentLotOrderByCreateDateDesc(lotNumber);
// Optional<ReagentSupplyHistory> lastestSupply = reagentSupplyRepository.findFirstByLotNumberOrderByReceiptDateDesc(lotNumber);

// if(lastestSupply.isPresent() && latestUsage.isPresent()){
// if(latestUsage.get().getCreateDate().after(lastestSupply.get().getReceiptDate())){
//      // Latest is a usage event (quantity is already in base unit 'mL')
// ReagentUsageHistory reagentUsageHistory = latestUsage.get();
// return new LatestStockInfo(reagentUsageHistory.getRemainQuantity(), "mL");
// } else {
//                 // Latest is a supply event
//                 ReagentSupplyHistory supply = lastestSupply.get();
//                 return new LatestStockInfo(supply.getQuantityReceived(), supply.getUnit());
//             }

// } else if(latestUsage.isPresent()){
//     //Only usage record exist
//     ReagentUsageHistory reagentUsageHistory = latestUsage.get();
//     return new LatestStockInfo(reagentUsageHistory.getRemainQuantity(), "mL");

// } else if(lastestSupply.isPresent()){
//   //Only supply record exist
//   ReagentSupplyHistory reagentSupplyHistory = lastestSupply.get();
//   return new LatestStockInfo(reagentSupplyHistory.getQuantityReceived(), reagentSupplyHistory.getUnit());

// }else{
//            // No history found, assume starting quantity is 0.0
//             return new LatestStockInfo(0.0, "mL"); 

// }
    
// }

    // --- Automated Test Result Processing (Event/Client Driven) ---
    
    /**
     * Processes reagent usage from a finalized test result (e.g., triggered by a Kafka event).
     * This method handles the automatic deduction from instrument-reported usage.
     * @param testResultId The ID of the test result containing usage details.
     */
    // @Transactional
    // public void processReagentUsageFromTestResult(String testResultId) {
    //     TestResultResponseDTO usageDTO = testOrderClient.getTestResultById(testResultId);

    //     if (usageDTO == null || usageDTO.getReagentsUsed() == null || usageDTO.getReagentsUsed().isEmpty()) {
    //         log.warn("No valid reagent usage found for test result ID: ", testResultId);
    //         return;
    //     }

    //     String auditUser = "system-automated"; // Default audit user for automated process

    //     // 1. Iterate over every reagent consumed in the test result
    //     for (ReagentConsumedDTO reagent : usageDTO.getReagentsUsed()) {
    //         try {
    //             // Ensure required fields for this specific reagent are present
    //             validateSingleReagentConsumption(reagent);

    //             LatestStockInfo latestStockInfo = getLatestStockInfoForLot(reagent.getReagentLot());
                
    //             double stockInBaseUnit;
    //             double usageInBaseUnit;

    //             stockInBaseUnit = UnitConverter.convertToBaseUnit(latestStockInfo.quantity(), latestStockInfo.unitOfMeasure());
    //             usageInBaseUnit = UnitConverter.convertToBaseUnit(reagent.getQuantityUsed(), reagent.getUnitOfMeasure());
                
    //             double newRemainQuantity = stockInBaseUnit - usageInBaseUnit;

    //             if (newRemainQuantity < 0) {
    //                 log.error("INVENTORY ERROR: Lot {} resulted in negative stock (Available: {} mL, Used: {} mL).", 
    //                     reagent.getReagentLot(), stockInBaseUnit, usageInBaseUnit);
    //                 // Continue processing other reagents even if one lot is negative
    //             }
                
    //             // 2. Create and Save the ReagentUsageHistory record
    //             ReagentUsageHistory usageRecord = ReagentUsageHistory.builder()
    //                     .reagentLot(reagent.getReagentLot())
    //                     .reagentName(reagent.getReagentName())
    //                     .quantityUsed(reagent.getQuantityUsed()) 
    //                     .unitOfMeasure(reagent.getUnitOfMeasure()) 
    //                     .resultId(usageDTO.getResultId())
    //                     .resultCode(usageDTO.getResultCode())
    //                     .orderCode(usageDTO.getOrderCode())
    //                     .testType(usageDTO.getTestType() != null ? usageDTO.getTestType() : "TEST_RESULT_DEDUCTION")
    //                     .processedAt(usageDTO.getProcessedAt() != null ? usageDTO.getProcessedAt() : new Date())
    //                     .remainQuantity(newRemainQuantity) 
    //                     .createdBy(auditUser)
    //                     .build();
                        
    //             reagentUsageRepository.save(usageRecord);
    //             log.info("Processed automated usage for lot {} (Result {}). Remaining: {} mL", 
    //                 reagent.getReagentLot(), usageDTO.getResultId(), newRemainQuantity);

    //         } catch (IllegalArgumentException e) {
    //             log.error("Unit conversion failed for lot {}. Error: {}", reagent.getReagentLot(), e.getMessage());
    //             // Skip this reagent and continue the loop
    //         } catch (ReagentUsageValidationException e) {
    //             log.error("Validation failed for lot {} in automated process. Error: {}", reagent.getReagentLot(), e.getErrors());
    //             // Skip this reagent and continue the loop
    //         }
    //     }
    // }
    private void validateSingleReagentConsumption(ReagentConsumedDTO reagent) {
        Map<String, String> errors = new HashMap<>();
        
        if (reagent.getReagentLot() == null || reagent.getReagentLot().isBlank()) {
            errors.put("reagentLot", "Reagent Lot is required for consumption logging.");
        }
        // if (reagent.getQuantityUsed() == null || reagent.getQuantityUsed() <= 0) {
        //     errors.put("quantityUsed", "Quantity Used must be a positive value.");
        // }
        if (reagent.getUnitOfMeasure() == null || reagent.getUnitOfMeasure().isBlank()) {
             errors.put("unitOfMeasure", "Unit of Measure is required.");
        }

        if (!errors.isEmpty()) {
            throw new ReagentUsageValidationException("Individual reagent consumption validation failed.", errors);
        }
    }


private TestResultResponseDTO validateReagentUsageInput(ReagentUsageInputDTO data, Map<String, String> errors){
if(!StringUtils.hasText(data.getResultId())){
    errors.put("resultId", RESULT_ID_REQUIRED);
}

    TestResultResponseDTO resultData = null;
    try {
        resultData = testOrderClient.getTestResultById(data.getResultId());
    } catch (RuntimeException e) {
        errors.put("resultId", "Failed to connect to Test Order Service: " + e.getMessage());
    }

    if (resultData == null) {
        errors.put("resultId", "Test result not found in Test Order Service: " + data.getResultId());
    }
        if (!errors.isEmpty()) {
        throw new ReagentUsageValidationException("Validation failed", errors);
    }
return resultData;
}

@Override
@Transactional
public ReagentUsageOutputDTO logNewUsageHistory(ReagentUsageInputDTO data){
Map<String, String> errors = new HashMap<>();

TestResultResponseDTO resultData = validateReagentUsageInput(data, errors);

        ReagentUsageOutputDTO lastLoggedUsage = null;
        String auditUser = null;

        for (ReagentConsumedDTO reagent : resultData.getReagentsUsed()) {
            try {
                // Validate individual reagent data
                validateSingleReagentConsumption(reagent);

                // 3. Get latest stock and calculate new quantity
                // LatestStockInfo latestStockInfo = getLatestStockInfoForLot(reagent.getReagentLot());
                
                // double stockInBaseUnit = UnitConverter.convertToBaseUnit(latestStockInfo.quantity(), latestStockInfo.unitOfMeasure());
                // double usageInBaseUnit = UnitConverter.convertToBaseUnit(reagent.getQuantityUsed(), reagent.getUnitOfMeasure());
                
                // double newRemainQuantity = stockInBaseUnit - usageInBaseUnit;

                // if (newRemainQuantity < 0) {
                //     log.error("INVENTORY ERROR: Lot {} resulted in negative stock (Available: {} mL, Used: {} mL).", 
                //         reagent.getReagentLot(), stockInBaseUnit, usageInBaseUnit);
                    
                //     // Throw exception to prevent logging if stock is insufficient for manual trigger
                //     throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                //         String.format("Usage exceeds current stock for lot %s. Available: %.3f mL. Requested: %.3f mL.", 
                //                 reagent.getReagentLot(), stockInBaseUnit, usageInBaseUnit));
                // }

                // 4. Create and Save the ReagentUsageHistory record
                ReagentUsageHistory usageRecord = ReagentUsageHistory.builder()
                        .reagentLot(reagent.getReagentLot())
                        .reagentName(reagent.getReagentName())
                        .quantityUsed(reagent.getQuantityUsed())
                        .unitOfMeasure(reagent.getUnitOfMeasure())
                        .resultId(resultData.getResultId())
                        .resultCode(resultData.getResultCode())
                        .orderCode(resultData.getOrderCode())
                        // Replaced usageType with testType
                        .testType(resultData.getTestType())
                        .processedAt(resultData.getProcessedAt() != null ? resultData.getProcessedAt() : new Date())
                        .remainQuantity(0.0)
                        .createdBy(auditUser)
                        .build();

                ReagentUsageHistory savedRecord = reagentUsageRepository.save(usageRecord);
                lastLoggedUsage = this.toDTO(savedRecord);
                // log.info("Saved manual usage history for lot {}. New Remaining: {} mL", reagent.getReagentLot(), newRemainQuantity);

            } catch (IllegalArgumentException e) {
                // Unit conversion failure is a BAD_REQUEST
                log.error("Unit conversion failed for lot {}. Error: {}", reagent.getReagentLot(), e.getMessage());
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unit validation failed for lot " + reagent.getReagentLot() + ": " + e.getMessage());
            } catch (ReagentUsageValidationException e) {
                 // Individual reagent validation failure
                log.error("Validation failed for lot {}. Error: {}", reagent.getReagentLot(), e.getErrors());
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reagent data is invalid for lot " + reagent.getReagentLot() + ". Errors: " + e.getErrors());
            }
        }

        
        // Return the last processed usage record
        return lastLoggedUsage;

}

@Override
public Page<ReagentUsageOutputDTO> getUsageHistory(
String searchTerm,
int page,
int size,
String sortBy,
String sortDirection
){

    final String search = StringUtils.hasText(searchTerm) ? searchTerm : "";
    final String sortField = StringUtils.hasText(sortBy) ? sortBy : DEFAULT_SORT_BY;
    final Sort.Direction direction = DEFAULT_SORT_DIRECTION.equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
    final Sort sort = Sort.by(direction, sortField);
    final var pageable = PageRequest.of(page, size, sort);

Page<ReagentUsageHistory> pagedResults;
if(StringUtils.hasText(search)){
    pagedResults = reagentUsageRepository.findBySearchTerm(search.trim(), pageable);
} else{
    pagedResults = reagentUsageRepository.findByIsDeletedFalse(pageable);
}


List<ReagentUsageOutputDTO> dtoList = pagedResults.getContent().stream()
.map(this::toDTO)
.collect(Collectors.toList());
return new PageImpl<>(dtoList, pageable, pagedResults.getTotalElements()); 

}

@Override
public ReagentUsageOutputDTO getUsageById(String id){
    ReagentUsageHistory record = reagentUsageRepository.findById(id)
    .orElseThrow(() -> new RuntimeException("Reagent usage record not found: " + id));
    return toDTO(record);
}

public boolean deleteUsage(String id){
    ErrorHandler.validateObjectId(id);

    ReagentUsageHistory reagentUsageHistory = reagentUsageRepository.findByIdAndIsDeletedFalse(id)
    .orElse(null);

    if (reagentUsageHistory == null) return false;

    reagentUsageHistory.setDeleted(true);
    reagentUsageRepository.save(reagentUsageHistory);
    return true;
}

}

