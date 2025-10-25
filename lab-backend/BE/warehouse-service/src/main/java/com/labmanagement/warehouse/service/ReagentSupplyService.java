package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.client.InstrumentClient;
import com.labmanagement.warehouse.dto.ReagentResponseDTO;
import com.labmanagement.warehouse.dto.ReagentSupplyFilterDTO;
import com.labmanagement.warehouse.dto.ReagentSupplyInputDTO;
import com.labmanagement.warehouse.util.ReagentSupplyValidationException;
import com.labmanagement.warehouse.dto.ReagentSupplyOutputDTO;
import com.labmanagement.warehouse.interfaces.ReagentSupplyInterface;
import com.labmanagement.warehouse.model.ReagentSupplyHistory;
import com.labmanagement.warehouse.repository.ReagentSupplyRepository;
import com.labmanagement.warehouse.util.NoMatchingReagentSupplyException;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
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

    private static final Pattern REAGENT_ID_PATTERN = Pattern.compile("^[0-9a-fA-F]{24}$");
    private static final Pattern PO_NUMBER_PATTERN = Pattern.compile("^PO-\\d{4}-\\d{4}$");
    private static final Pattern VENDOR_ID_PATTERN = Pattern.compile("^[A-Z]{2}-\\d{4}$");
    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final List<String> VALID_UNITS = List.of("Box", "Bottle", "mL", "Gram", "Kit", "Unit");

    private static final String REAGENT_REQUIRED_ERROR = "Reagent's Id is required.";
    private static final String PO_REQUIRED_ERROR = "PO's number is required.";
    private static final String VENDORNAME_REQUIRED_ERROR = "Vendor's name is required.";
    private static final String Quantity_REQUIRED_ERROR = "Quantity is required.";
    private static final String UOM_REQUIRED_ERROR = "Unit is required.";
    private static final String STORAGELOCATION_REQUIRED_ERROR = "Storage's location is required.";
    private static final String USERID_REQUIRED_ERROR = "User's id is required.";
    private static final String VENDORID_REQUIRED_ERROR = "Vendor's location is required.";
    private static final String INVALID_REAGENT_ID = "Instrument Reagent ID must be a valid 24-character hex ID.";
    private static final String INVALID_PO_NUMBER = "Purchase Order number must be in the format 'PO-YYYY-####', e.g., PO-2025-0001.";
    private static final String INVALID_VENDOR_ID = "Vendor ID must be in the format 'XX-####', e.g., VE-0001.";
    private static final String INVALID_QUANTITY = "Quantity must be a positive decimal number greater than 0.";
    private static final String QUANTITY_INVALID_FORMAT = "Quantity must be a number";
    private static final String INVALID_UNIT_OF_MEASURE = "Unit of measure must be one of: " + String.join(", ", VALID_UNITS) + ".";
    private static final String PO_DUPLICATE_ERROR = "PO's number is already exist.";
    private static final String INVALID_DATE_FORMAT = "Date must be in the format YYYY-MM-DD.";
    private static final String INVALID_QUANTITY_FILTER_FORMAT = "Filter quantity must be a valid positive number.";



    private void validateReagentSupplyInput(ReagentSupplyInputDTO dto, Map<String, String> errors) {
        
        if (!StringUtils.hasText(dto.getReagentId())) { errors.put("reagentId", REAGENT_REQUIRED_ERROR); }
        if (!StringUtils.hasText(dto.getPurchaseOrderNumber())) { errors.put("purchaseOrderNumber", PO_REQUIRED_ERROR); }
        if (!StringUtils.hasText(dto.getVendorName())) { errors.put("vendorName", VENDORNAME_REQUIRED_ERROR); }
        
        if (!StringUtils.hasText(dto.getUnitOfMeasure())) { 
            errors.put("unitOfMeasure", UOM_REQUIRED_ERROR); 
        } else if (!VALID_UNITS.contains(dto.getUnitOfMeasure())) {
            errors.put("unitOfMeasure", INVALID_UNIT_OF_MEASURE);
        }

        if (!StringUtils.hasText(dto.getInitialStorageLocation())) { errors.put("initialStorageLocation", STORAGELOCATION_REQUIRED_ERROR); }
        if (!StringUtils.hasText(dto.getReceivedByUserId())) { errors.put("receivedByUserId", USERID_REQUIRED_ERROR); }
        if (!StringUtils.hasText(dto.getVendorId())) { errors.put("vendorId", VENDORID_REQUIRED_ERROR); }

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
        if (StringUtils.hasText(dto.getPurchaseOrderNumber()) && !PO_NUMBER_PATTERN.matcher(dto.getPurchaseOrderNumber()).matches()) {
            errors.put("purchaseOrderNumber", INVALID_PO_NUMBER);
        }
        if (StringUtils.hasText(dto.getVendorId()) && !VENDOR_ID_PATTERN.matcher(dto.getVendorId()).matches()) {
            errors.put("vendorId", INVALID_VENDOR_ID);
        }
    }

    /**
     * Logs a new reagent shipment receipt and creates an immutable history record.
     */
    @Override
    public ReagentSupplyOutputDTO logNewSupplyReceipt(ReagentSupplyInputDTO dto) {
        Map<String, String> errors = new HashMap<>();
        validateReagentSupplyInput(dto, errors);
         String po = dto.getPurchaseOrderNumber().trim();
        Optional<ReagentSupplyHistory> duplicate = reagentSupplyRepository.findByPurchaseOrderNumber(po);
        if(duplicate.isPresent()){
                errors.put("purchase order", PO_DUPLICATE_ERROR);
        }
         if (!errors.isEmpty()) {
            throw new ReagentSupplyValidationException("Validation failed", errors);
        }
        // Fetch reagent metadata from Instrument Service
        ReagentResponseDTO reagentData = instrumentClient.getReagentById(dto.getReagentId());
        if (reagentData == null) {
            throw new RuntimeException("Reagent not found in Instrument Service: " + dto.getReagentId());
        }


         Double parsedQuantity;
         parsedQuantity = Double.parseDouble(dto.getQuantityReceived());

        // Map input DTO to entity
        ReagentSupplyHistory entity = new ReagentSupplyHistory();
        entity.setReagentId(dto.getReagentId());
        entity.setPurchaseOrderNumber(dto.getPurchaseOrderNumber());
        entity.setVendorName(dto.getVendorName());
        entity.setVendorId(dto.getVendorId());
        entity.setQuantityReceived(parsedQuantity);
        entity.setUnitOfMeasure(dto.getUnitOfMeasure());
        entity.setInitialStorageLocation(dto.getInitialStorageLocation());
        entity.setReceivedByUserId(dto.getReceivedByUserId());
        entity.setReceiptDate(new Date()); // current timestamp
        entity.setStatus("Received"); // default initial status

        // Enrich entity with reagent metadata (snapshot from Instrument Service)
        entity.setReagentCode(reagentData.getReagentCode());
        entity.setName(reagentData.getName());
        entity.setCatalogNumber(reagentData.getCatalogNumber());
        entity.setManufacturer(reagentData.getManufacturer());
        entity.setLotNumber(reagentData.getLotNumber());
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
    public List<ReagentSupplyOutputDTO> getSupplyHistory(ReagentSupplyFilterDTO filter) {

         Map<String, String> errors = new HashMap<>();
        LocalDate localStartDate = null;
        LocalDate localEndDate = null;

        if (StringUtils.hasText(filter.getStartDate())) {
            String startDateStr = filter.getStartDate().trim();
        if (!DATE_PATTERN.matcher(startDateStr).matches()) {
                errors.put("startDate", INVALID_DATE_FORMAT);
         } else {
                try {
                    localStartDate = LocalDate.parse(startDateStr, DATE_FORMATTER);
                } catch (DateTimeParseException e) {
                    errors.put("startDate", INVALID_DATE_FORMAT);
                }
            }
        }

        if (StringUtils.hasText(filter.getEndDate())) {
            String endDateStr = filter.getEndDate().trim();
        if (!DATE_PATTERN.matcher(endDateStr).matches()) {
                errors.put("endDate", INVALID_DATE_FORMAT);
            } else {
                try {
                    localEndDate = LocalDate.parse(endDateStr, DATE_FORMATTER);
                } catch (DateTimeParseException e) {
                    errors.put("endDate", INVALID_DATE_FORMAT);
                }
            }
        }

        Double parsedQuantity = null;
        if (StringUtils.hasText(filter.getQuantity())) {
             try {
                parsedQuantity = Double.parseDouble(filter.getQuantity().trim());
                if (parsedQuantity <= 0) {
                    errors.put("quantity", INVALID_QUANTITY_FILTER_FORMAT);
                }
            } catch (NumberFormatException e) {
                errors.put("quantity", INVALID_QUANTITY_FILTER_FORMAT);
            }
        }
        final Double filterQuantity = parsedQuantity;

        if (!errors.isEmpty()) {
            throw new ReagentSupplyValidationException("Validation failed", errors);
        }

        if (!StringUtils.hasText(filter.getReagentName()) &&
            !StringUtils.hasText(filter.getVendorName()) &&
            !StringUtils.hasText(filter.getUnitOfMeasure()) &&
            filter.getQuantity() == null && 
            localStartDate == null && localEndDate == null) {

            return reagentSupplyRepository.findAll()
                    .stream()
                    .map(this::mapToOutputDTO)
                    .collect(Collectors.toList());
        }

        String reagentName = StringUtils.hasText(filter.getReagentName()) ? filter.getReagentName() : "";
        String vendorName = StringUtils.hasText(filter.getVendorName()) ? filter.getVendorName() : "";
        String unitOfMeasure = StringUtils.hasText(filter.getUnitOfMeasure()) ? filter.getUnitOfMeasure() : "";
        Date start = localStartDate != null
                ? Date.from(localStartDate.atStartOfDay(ZoneId.systemDefault()).toInstant())
                : new Date(0);

        // End date: if null, use current time (or current date end-of-day for precision)
        Date end = localEndDate != null
                ? Date.from(localEndDate.atTime(LocalTime.MAX)
                        .atZone(ZoneId.systemDefault()).toInstant())
                : new Date(); 

        // Perform query
        List<ReagentSupplyHistory> results = reagentSupplyRepository
                .findByNameContainingIgnoreCaseAndVendorNameContainingIgnoreCaseAndUnitOfMeasureContainingIgnoreCaseAndReceiptDateBetween(
                        reagentName,
                        vendorName,
                        unitOfMeasure,
                        start,
                        end
                );

        List<ReagentSupplyHistory> finalResults = results;
        if (filterQuantity != null) {
            finalResults = results.stream()
                .filter(r -> Math.abs(r.getQuantityReceived() - filterQuantity) < 0.0001) 
                .collect(Collectors.toList());
        }

        if (finalResults.isEmpty()) {
            throw new NoMatchingReagentSupplyException("Log not found");
        }

        return finalResults.stream()
                .map(this::mapToOutputDTO)
                .collect(Collectors.toList());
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
        return ReagentSupplyOutputDTO.builder()
                .id(entity.getId())
                .ReagentId(entity.getReagentId())
                .reagentCode(entity.getReagentCode())
                .name(entity.getName())
                .catalogNumber(entity.getCatalogNumber())
                .manufacturer(entity.getManufacturer())
                .lotNumber(entity.getLotNumber())
                .expirationDate(entity.getExpirationDate())
                .purchaseOrderNumber(entity.getPurchaseOrderNumber())
                .vendorName(entity.getVendorName())
                .quantityReceived(entity.getQuantityReceived())
                .unitOfMeasure(entity.getUnitOfMeasure())
                .receiptDate(entity.getReceiptDate())
                .receivedByUserId(entity.getReceivedByUserId())
                .initialStorageLocation(entity.getInitialStorageLocation())
                .status(entity.getStatus())
                .build();
    }
}
