package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.client.InstrumentClient;
import com.labmanagement.warehouse.dto.ReagentResponseDTO;
import com.labmanagement.warehouse.dto.ReagentSupplyFilterDTO;
import com.labmanagement.warehouse.dto.ReagentSupplyInputDTO;
import com.labmanagement.warehouse.dto.ReagentSupplyOutputDTO;
import com.labmanagement.warehouse.interfaces.ReagentSupplyInterface;
import com.labmanagement.warehouse.model.ReagentSupplyHistory;
import com.labmanagement.warehouse.repository.ReagentSupplyRepository;
import com.labmanagement.warehouse.util.NoMatchingReagentSupplyException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer implementing the business logic for reagent supply history management.
 * Provides immutable history tracking of vendor-supplied reagents.
 */
@Service
@RequiredArgsConstructor
public class ReagentSupplyService implements ReagentSupplyInterface {

    private final ReagentSupplyRepository reagentSupplyRepository;
    private final InstrumentClient instrumentClient;

    /**
     * Logs a new reagent shipment receipt and creates an immutable history record.
     */
    @Override
    public ReagentSupplyOutputDTO logNewSupplyReceipt(ReagentSupplyInputDTO dto) {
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

        // No filter provided → return all
        if (!StringUtils.hasText(filter.getReagentName()) &&
            !StringUtils.hasText(filter.getVendorName()) &&
            !StringUtils.hasText(filter.getUnitOfMeasure()) &&
            filter.getStartDate() == null && filter.getEndDate() == null) {

            return reagentSupplyRepository.findAll()
                    .stream()
                    .map(this::mapToOutputDTO)
                    .collect(Collectors.toList());
        }

// Set name/vendor filter to "" if null/empty, so the Containing query still works (matches all)
        String reagentName = StringUtils.hasText(filter.getReagentName()) ? filter.getReagentName() : "";
        String vendorName = StringUtils.hasText(filter.getVendorName()) ? filter.getVendorName() : "";
        String unitOfMeasure = StringUtils.hasText(filter.getUnitOfMeasure()) ? filter.getUnitOfMeasure() : "";
        // Handle null-safe date range
        // Start date: if null, use epoch (start of time)
        Date start = filter.getStartDate() != null
                ? Date.from(filter.getStartDate().atStartOfDay(ZoneId.systemDefault()).toInstant())
                : new Date(0); // epoch fallback

        // End date: if null, use current time (or current date end-of-day for precision)
        Date end = filter.getEndDate() != null
                ? Date.from(filter.getEndDate().atTime(LocalTime.MAX)
                        .atZone(ZoneId.systemDefault()).toInstant())
                : new Date(); // current time fallback

        // Perform query
        List<ReagentSupplyHistory> results = reagentSupplyRepository
                .findByNameContainingIgnoreCaseAndVendorNameContainingIgnoreCaseAndUnitOfMeasureContainingIgnoreCaseAndReceiptDateBetween(
                        reagentName,
                        vendorName,
                        unitOfMeasure,
                        start,
                        end
                );
        if (results.isEmpty()) {
            throw new NoMatchingReagentSupplyException("Log not found");
        }

        return results.stream()
                .map(this::mapToOutputDTO)
                .collect(Collectors.toList());
    }
    /**
     * Retrieve one reagent supply record by its ID.
     */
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
