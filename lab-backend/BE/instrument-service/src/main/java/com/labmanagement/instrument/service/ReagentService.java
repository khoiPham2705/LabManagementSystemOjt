package com.labmanagement.instrument.service;

import com.labmanagement.instrument.dto.ReagentInputDTO;
import com.labmanagement.instrument.dto.ReagentOutputDTO;
import com.labmanagement.instrument.interfaces.ReagentInterface; // Correct interface package
import com.labmanagement.instrument.model.Reagent;
import com.labmanagement.instrument.repository.ReagentRepository;
import com.labmanagement.instrument.util.ErrorHandler; // Utility for ID validation
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.Date;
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

        // Note: Converting java.util.Date to java.time types for DTO consistency
        return ReagentOutputDTO.builder()
                .id(reagent.getId())
                .reagentCode(reagent.getReagentCode())
                .name(reagent.getName())
                .description(reagent.getDescription())
                .catalogNumber(reagent.getCatalogNumber())
                .manufacturer(reagent.getManufacturer())
                .lotNumber(reagent.getLotNumber())
                .expirationDate(reagent.getExpirationDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate())
                .createdAt(reagent.getCreatedAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime())
                .updatedAt(reagent.getUpdatedAt().toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime())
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
        // Convert java.time.LocalDate back to java.util.Date for the Model
        reagent.setExpirationDate(Date.from(input.getExpirationDate().atStartOfDay(ZoneId.systemDefault()).toInstant()));
        return reagent;
    }


    // --- CRUD Operations ---

    /**
     * Create new reagent, generating a sequential code and checking for duplicates.
     */
    @Override
    public ReagentOutputDTO createReagent(ReagentInputDTO data) {
        // Check for duplicate (same name + lotNumber)
        Optional<Reagent> duplicate = reagentRepository.findByNameAndLotNumber(data.getName(), data.getLotNumber());
        if (duplicate.isPresent()) {
            throw new DuplicateKeyException("A reagent with the same name and lot number already exists");
        }

        Reagent newReagent = toEntity(data);
        newReagent.setReagentCode(generateReagentCode());

        Reagent savedReagent = reagentRepository.save(newReagent);
        return toDTO(savedReagent);
    }

    /**
     * Get all reagents, ordered by creation date (descending).
     */
    @Override
    public List<ReagentOutputDTO> getAllReagents() {
        // Uses the method defined in the repository for sorted output
        List<Reagent> reagents = reagentRepository.findAllByOrderByCreatedAtDesc();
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
        Reagent reagent = reagentRepository.findByReagentCode(code).orElse(null);
        return toDTO(reagent);
    }

    /**
     * Update reagent by ID
     */
    @Override
    public ReagentOutputDTO updateReagent(String id, ReagentInputDTO data) {
        ErrorHandler.validateObjectId(id); // Validate ID format
        Optional<Reagent> optionalReagent = reagentRepository.findById(id);
        if (optionalReagent.isEmpty()) return null;

        Reagent reagent = optionalReagent.get();
        
        // Determine the values to check for duplicates
        String newName = data.getName() != null ? data.getName() : reagent.getName();
        String newLotNumber = data.getLotNumber() != null ? data.getLotNumber() : reagent.getLotNumber();
        
        // Check for duplicate if name or lot number is being changed
        if (!newName.equals(reagent.getName()) || !newLotNumber.equals(reagent.getLotNumber())) {
             Optional<Reagent> duplicate = reagentRepository.findByNameAndLotNumberAndIdNot(
                    newName,
                    newLotNumber,
                    id
             );
             if (duplicate.isPresent()) {
                 throw new DuplicateKeyException("A reagent with the same name and lot number already exists");
             }
        }

        // Apply updates to allowed fields (reagentCode remains unchanged)
        if (data.getName() != null) reagent.setName(data.getName());
        if (data.getDescription() != null) reagent.setDescription(data.getDescription());
        if (data.getCatalogNumber() != null) reagent.setCatalogNumber(data.getCatalogNumber());
        if (data.getManufacturer() != null) reagent.setManufacturer(data.getManufacturer());
        if (data.getLotNumber() != null) reagent.setLotNumber(data.getLotNumber());
        if (data.getExpirationDate() != null) {
             reagent.setExpirationDate(Date.from(data.getExpirationDate().atStartOfDay(ZoneId.systemDefault()).toInstant()));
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
        if (!reagentRepository.existsById(id)) return false;

        reagentRepository.deleteById(id);

        // --- Re-sequencing Logic ---
        // Retrieve all remaining reagents sorted by creation date
        List<Reagent> remainingReagents = reagentRepository.findAllByOrderByCreatedAtDesc();
        
        // Start index from the count (since we are iterating in descending creation order)
        int index = remainingReagents.size();
        
        for (Reagent reagent : remainingReagents) {
            // Re-assign the code in descending order based on index
            reagent.setReagentCode(String.format("REA-%04d", index--));
            reagentRepository.save(reagent);
        }

        return true;
    }

    /**
     * Get multiple reagents by IDs
     */
    @Override
    public List<ReagentOutputDTO> getReagentsByIds(List<String> ids) {
        ErrorHandler.validateArrayObjectIds(ids, "IDs"); // Validate array of IDs
        List<Reagent> reagents = reagentRepository.findAllById(ids);
        return reagents.stream().map(this::toDTO).collect(Collectors.toList());
    }
}
