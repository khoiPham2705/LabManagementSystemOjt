package com.labmanagement.instrument.service;

import com.labmanagement.instrument.dto.ReagentInputDTO;
import com.labmanagement.instrument.dto.ReagentOutputDTO;
import com.labmanagement.instrument.dto.ReagentUpdateInputDTO;
import com.labmanagement.instrument.interfaces.ReagentInterface; // Correct interface package
import com.labmanagement.instrument.model.Reagent;
import com.labmanagement.instrument.repository.ReagentRepository;
import com.labmanagement.instrument.util.ErrorHandler; // Utility for ID validation
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ReagentService implements ReagentInterface {

    @Autowired
    private ReagentRepository reagentRepository;

    // --- Helper Methods ---

    /**
     * Generates a new unique sequential reagent code (e.g., REA-0001, REA-0002).
     */
    private String generateReagentCode() {
        // Get total count + 1 and format to REA-000X
        long count = reagentRepository.count() + 1;
        return String.format("REA-%04d", count);
    }

    /**
     * Converts the Reagent entity to the ReagentOutputDTO for client response.
     */
    private ReagentOutputDTO toDTO(Reagent reagent) {
        if (reagent == null) return null;


        return ReagentOutputDTO.builder()
                .id(reagent.getId())
                .reagentCode(reagent.getReagentCode())
                .name(reagent.getName())
                .description(reagent.getDescription())
                .catalogNumber(reagent.getCatalogNumber())
                .manufacturer(reagent.getManufacturer())
                .lotNumber(reagent.getLotNumber())
                .expirationDate(reagent.getExpirationDate())
                .createdAt(reagent.getCreatedAt())
                .updatedAt(reagent.getUpdatedAt())
                .build();
    }

    /**
     * Converts the ReagentInputDTO to a Reagent entity.
     */
    private Reagent toEntity(ReagentInputDTO input) {
        Reagent reagent = new Reagent();
        reagent.setName(input.getName());
        reagent.setDescription(input.getDescription());
        reagent.setCatalogNumber(input.getCatalogNumber());
        reagent.setManufacturer(input.getManufacturer());
        reagent.setLotNumber(input.getLotNumber());
        reagent.setExpirationDate(input.getExpirationDate());
        return reagent;
    }


    // --- CRUD Operations ---

    /**
     * Create new reagent, generating a sequential code and checking for duplicates.
     */
    @Override
    public ReagentOutputDTO createReagent(ReagentInputDTO data) {
        // Check for duplicate (same name + lotNumber)
        Optional<Reagent> duplicate = reagentRepository.findByNameAndLotNumberAndIsDeletedFalse(data.getName(), data.getLotNumber());
        if (duplicate.isPresent()) {
            throw new DuplicateKeyException("A reagent with the same name and lot number already exists");
        }

        Reagent newReagent = toEntity(data);
        newReagent.setReagentCode(generateReagentCode());
        newReagent.setDeleted(false);
        Reagent savedReagent = reagentRepository.save(newReagent);
        return toDTO(savedReagent);
    }

    /**
     * Get all reagents, ordered by creation date (descending).
     */
    @Override
    public List<ReagentOutputDTO> getAllReagents() {
        // Uses the method defined in the repository for sorted output
        List<Reagent> reagents = reagentRepository.findByIsDeletedFalseOrderByCreatedAtDesc();
        return reagents.stream().map(this::toDTO).collect(Collectors.toList());
    }

    /**
     * Get one reagent by ID
     */
    @Override
    public ReagentOutputDTO getReagentById(String id) {
        ErrorHandler.validateObjectId(id); // Validate ID format
        Reagent reagent = reagentRepository.findById(id).orElse(null);
        return toDTO(reagent);
    }

    /**
     * Get one reagent by its unique sequential code
     */
    @Override
    public ReagentOutputDTO getReagentByCode(String code) {
        Reagent reagent = reagentRepository.findByReagentCodeAndIsDeletedFalse(code).orElse(null);
        return toDTO(reagent);
    }

    /**
     * Update reagent by ID
     */
    @Override
    public ReagentOutputDTO updateReagent(String id, ReagentUpdateInputDTO data) {
        ErrorHandler.validateObjectId(id); // Validate ID format
        Optional<Reagent> optionalReagent = reagentRepository.findById(id);
        if (optionalReagent.isEmpty()) return null;

        Reagent reagent = optionalReagent.get();
        
        // Determine the values to check for duplicates
        String newName = data.getName() != null ? data.getName() : reagent.getName();
        String newLotNumber = data.getLotNumber() != null ? data.getLotNumber() : reagent.getLotNumber();
        
        // Name
        if (StringUtils.hasText(data.getName())) {
             reagent.setName(data.getName().trim());
        }

        // Description
        if (StringUtils.hasText(data.getDescription())) {
            reagent.setDescription(data.getDescription().trim());
        }

        // Catalog Number (Pattern validation handled by @Valid in controller if value is present)
        if (StringUtils.hasText(data.getCatalogNumber())) {
            reagent.setCatalogNumber(data.getCatalogNumber().trim());
        }

        // Manufacturer
        if (StringUtils.hasText(data.getManufacturer())) {
            reagent.setManufacturer(data.getManufacturer().trim());
        }

        // Lot Number (Pattern validation handled by @Valid in controller if value is present)
        if (StringUtils.hasText(data.getLotNumber())) {
            reagent.setLotNumber(data.getLotNumber().trim());
        }

        // Expiration Date (FutureOrPresent validation handled by @Valid in controller if value is present)
        if (data.getExpirationDate() != null) {
             reagent.setExpirationDate(data.getExpirationDate());
        }

        // Check for duplicate if name or lot number is being changed
        if (!newName.equals(reagent.getName()) || !newLotNumber.equals(reagent.getLotNumber())) {
             Optional<Reagent> duplicate = reagentRepository.findByNameAndLotNumberAndIdNotAndIsDeletedFalse(
                    newName,
                    newLotNumber,
                    id
             );
             if (duplicate.isPresent()) {
                 throw new DuplicateKeyException("A reagent with the same name and lot number already exists");
             }
        }


        Reagent updatedReagent = reagentRepository.save(reagent);
        return toDTO(updatedReagent);
    }

    /**
     * Delete reagent by ID and re-sequence remaining codes.
     */
    @Override
    public boolean deleteReagent(String id) {
        ErrorHandler.validateObjectId(id); // Validate ID format
        Optional<Reagent> optionalReagent = reagentRepository.findById(id);
        if (optionalReagent.isEmpty()) return false;
        
        Reagent reagent = optionalReagent.get();
        
        // If it's already deleted, consider it a success or return false if the user expects a change.
        if (reagent.isDeleted()) {
             return false; // Already deleted
        }

        // Perform soft delete
        reagent.setDeleted(true);
        reagentRepository.save(reagent);
        return true;
    }

    /**
     * Get multiple reagents by IDs
     */
    @Override
    public List<ReagentOutputDTO> getReagentsByIds(List<String> ids) {
        ErrorHandler.validateArrayObjectIds(ids, "IDs"); // Validate array of IDs
        List<Reagent> reagents = reagentRepository.findAllByIdInAndIsDeletedFalse(ids);
        return reagents.stream().map(this::toDTO).collect(Collectors.toList());
    }
}
