package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.client.InstrumentClient;
import com.labmanagement.warehouse.dto.InstrumentInputDTO;
import com.labmanagement.warehouse.dto.InstrumentOutputDTO;
import com.labmanagement.warehouse.dto.InstrumentUpdateInputDTO;
import com.labmanagement.warehouse.interfaces.InstrumentInterface;
import com.labmanagement.warehouse.model.Instrument;
import com.labmanagement.warehouse.repository.InstrumentRepository;
import com.labmanagement.warehouse.util.ErrorHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InstrumentService implements InstrumentInterface{

    @Autowired
    private InstrumentRepository instrumentRepository;

    @Autowired
    private InstrumentClient instrumentClient; 
    
    // Direct injection of the internal ConfigService
    @Autowired
    private ConfigService configService;

    // Define the valid statuses once
    private static final List<String> VALID_MODES = List.of("Ready", "Inactive", "Maintenance");



    /**
     * Validates if a given mode string is one of the allowed operational statuses.
     */
    private void validateMode(String mode) {
        if (mode == null || mode.trim().isEmpty()) {
            throw new IllegalArgumentException("Instrument status mode cannot be empty.");
        }
        if (!VALID_MODES.contains(mode)) {
            throw new IllegalArgumentException("Invalid status mode '" + mode + "'. Must be one of: " + VALID_MODES);
        }
    }

    /**
     * Validates essential fields in the InstrumentInputDTO for creation and update.
     * Enforces non-empty name, non-empty createdBy, and valid status mode.
     */
    private void validateInputDTO(InstrumentInputDTO dto) {
        if (dto.getName() == null || dto.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Instrument name is required.");
        }


        if (dto.getCreatedBy() == null || dto.getCreatedBy().trim().isEmpty()) {
            throw new IllegalArgumentException("Created By user ID is required.");
        }

        if (dto.getStatus() != null && !dto.getStatus().trim().isEmpty()) {
            validateMode(dto.getStatus());
        }
    }

    // Attach reagent details to the transient field
    private Instrument attachReagents(Instrument instrument, List<Object> reagents) {
        instrument.setReagents(reagents);
        return instrument;
    }
    
    // Attach configuration details to the transient field
    private Instrument attachConfigurations(Instrument instrument, List<Object> configurations) {
        instrument.setConfigurationsDetails(configurations);
        return instrument;
    }


    //Generate instrument code (INT-0001, INT-0002, ...)
    private String generateInstrumentCode() {
        // Find the count of all existing documents (including deleted) to get a unique code index
        long count = instrumentRepository.count() + 1;
        return String.format("INT-%04d", count);
    }


    /**
     * Convert the Instrument entity to the InstrumentOutputDTO.
     */
    private InstrumentOutputDTO toDTO(Instrument instrument) {
        if (instrument == null) return null;

        InstrumentOutputDTO.ModeChangeDTO modeChangeDTO = null;
        if (instrument.getLastModeChange() != null) {
            var mc = instrument.getLastModeChange();
            modeChangeDTO = InstrumentOutputDTO.ModeChangeDTO.builder()
                    .previous(mc.getPrevious())
                    .newMode(mc.getNewMode())
                    .reason(mc.getReason())
                    .user(mc.getUser())
                    .time(mc.getTime())
                    .build();
        }

        // Mapping all fields, including transient/expanded ones
        return InstrumentOutputDTO.builder()
                .id(instrument.getId())
                .instrumentCode(instrument.getInstrumentCode())
                .name(instrument.getName())
                .status(instrument.getStatus())
                .reagentIds(instrument.getReagentIds())
                .configurationIds(instrument.getConfigurations())
                .reagents(instrument.getReagents())
                .configurations(instrument.getConfigurationsDetails()) 
                .lastModeChange(modeChangeDTO)
                .createdAt(instrument.getCreatedAt())
                .updatedAt(instrument.getUpdatedAt())
                .build();
    }


    // Create a new instrument
    public InstrumentOutputDTO createInstrument(InstrumentInputDTO input) {
        // Validate core fields: name and createdBy required, status must be valid if provided.
        validateInputDTO(input);

        if (instrumentRepository.findByNameAndDeletedIsFalse(input.getName()).isPresent()) {
            throw new IllegalArgumentException("Instrument with this name already exists");
        }

        // Assign default values if null, ensuring createdBy is handled after validation
        String createdBy = input.getCreatedBy(); 
        String initialStatus = input.getStatus() != null && !input.getStatus().trim().isEmpty() ? input.getStatus() : "Ready";
        
        String code = generateInstrumentCode();

        List<String> reagentIds = input.getReagentIds() != null ? input.getReagentIds() : new ArrayList<>();
        List<String> configIds = input.getConfigurations() != null ? input.getConfigurations() : new ArrayList<>();

        // Validate IDs if present
        if (!reagentIds.isEmpty()) ErrorHandler.validateArrayObjectIds(reagentIds, "reagentIds");
        if (!configIds.isEmpty()) ErrorHandler.validateArrayObjectIds(configIds, "configurations");

        Instrument instrument = Instrument.builder()
                .instrumentCode(code)
                .name(input.getName())
                .status(initialStatus)
                .reagentIds(reagentIds)
                .configurations(configIds)
                .createdBy(createdBy)
                .deleted(false)
                .createdAt(new Date())
                .updatedAt(new Date())
                .lastModeChange(new Instrument.ModeChange(
                        null,
                        initialStatus,
                        "Initial creation",
                        createdBy,
                        new Date()
                ))
                .build();

        instrumentRepository.save(instrument);
        return getInstrumentById(instrument.getId());
    }

    // Get all instruments
    public List<InstrumentOutputDTO> getAllInstruments() {
        List<Instrument> instruments = instrumentRepository.findAllByDeletedIsFalseOrderByCreatedAtDesc();
        List<Instrument> expanded = new ArrayList<>();

        for (Instrument instrument : instruments) {
            List<Object> reagents = new ArrayList<>();
            List<Object> configurations = new ArrayList<>();

            // Fetch Reagents (EXTERNAL CALL - uses WebClient)
            if (instrument.getReagentIds() != null && !instrument.getReagentIds().isEmpty()) {
                try {
                    reagents = instrumentClient.getClient()
                            .post()
                            .uri("/reagents/batch")
                            .bodyValue(new IdRequest(instrument.getReagentIds()))
                            .retrieve()
                            .bodyToMono(new ParameterizedTypeReference<List<Object>>() {})
                            .block();
                } catch (WebClientResponseException e) {
                    System.err.println("Error fetching reagents for instrument " + instrument.getId() + ": " + e.getMessage());
                }
            }
            
            // Fetch Configurations (INTERNAL CALL - uses direct service)
            if (instrument.getConfigurations() != null && !instrument.getConfigurations().isEmpty()) {
                try {
                   
                    configurations = configService.getConfigsByIds(instrument.getConfigurations()).stream()
                        .collect(Collectors.toList());
                } catch (Exception e) {
                    System.err.println("Error fetching configurations internally for instrument " + instrument.getId() + ": " + e.getMessage());
                }
            }
            
            // Attach all fetched details and add to expanded list
            Instrument attached = attachReagents(instrument, reagents);
            attached = attachConfigurations(attached, configurations);
            expanded.add(attached);
        }

        return expanded.stream().map(this::toDTO).collect(Collectors.toList());
    }


    // Get instrument by ID
    public InstrumentOutputDTO getInstrumentById(String id) {
        // Validate ID format first
        if (!ErrorHandler.isValidObjectId(id)) {
            throw new IllegalArgumentException("Invalid ID format");
        }
        
        // Find instrument by ID and ensure it's not deleted. Return null if not found.
        Instrument instrument = instrumentRepository.findByIdAndDeletedIsFalse(id).orElse(null);
        if (instrument == null) return null;

        List<Object> reagents = new ArrayList<>();
        List<Object> configurations = new ArrayList<>();

        // Fetch Reagents (EXTERNAL CALL - uses WebClient)
        if (instrument.getReagentIds() != null && !instrument.getReagentIds().isEmpty()) {
            try {
                reagents = instrumentClient.getClient()
                        .post()
                        .uri("/reagents/batch")
                        .bodyValue(new IdRequest(instrument.getReagentIds()))
                        .retrieve()
                        .bodyToMono(new ParameterizedTypeReference<List<Object>>() {})
                        .block();
            } catch (WebClientResponseException e) {
                System.err.println("Error fetching reagents for instrument " + instrument.getId() + ": " + e.getMessage());
            }
        }

        // Fetch Configurations (INTERNAL CALL - uses direct service)
        if (instrument.getConfigurations() != null && !instrument.getConfigurations().isEmpty()) {
            try {
                // FIX: Stream the result to convert List<ConfigOutputDTO> to List<Object>
                configurations = configService.getConfigsByIds(instrument.getConfigurations()).stream()
                    .collect(Collectors.toList());
            } catch (Exception e) {
                System.err.println("Error fetching configurations internally for instrument " + instrument.getId() + ": " + e.getMessage());
            }
        }
        
        // Attach all fetched details and convert to DTO
        Instrument attached = attachReagents(instrument, reagents);
        attached = attachConfigurations(attached, configurations);

        return toDTO(attached);
    }


    // Update instrument fields
    public InstrumentOutputDTO updateInstrument(String id, InstrumentUpdateInputDTO data) {
        // Validate ID format
        if (!ErrorHandler.isValidObjectId(id)) {
            throw new IllegalArgumentException("Invalid ID format");
        }

        // Find existing instrument (Return null if not found/deleted)
        Instrument instrument = instrumentRepository.findByIdAndDeletedIsFalse(id).orElse(null);
        if (instrument == null) return null;


        // Name uniqueness check
        if (!data.getName().equals(instrument.getName())) {
            if (instrumentRepository.findByNameAndIdNotAndDeletedIsFalse(data.getName(), id).isPresent()) {
                throw new IllegalArgumentException("Instrument with this name already exists");
            }
        }
        
        if(StringUtils.hasText(data.getName())){
            instrument.setName(data.getName().trim());
        }

        if (StringUtils.hasText(data.getStatus())) {
            instrument.setStatus(data.getStatus().trim());
        }

        if (data.getReagentIds() != null) {
            if (!data.getReagentIds().isEmpty()) ErrorHandler.validateArrayObjectIds(data.getReagentIds(), "reagentIds");
            instrument.setReagentIds(data.getReagentIds());
        }

        if (data.getConfigurations() != null) {
            if (!data.getConfigurations().isEmpty()) ErrorHandler.validateArrayObjectIds(data.getConfigurations(), "configurations");
            instrument.setConfigurations(data.getConfigurations());
        }
        

        
        instrument.setUpdatedAt(new Date());

        instrumentRepository.save(instrument);
        return getInstrumentById(instrument.getId());
    }

    // Change instrument mode
    public InstrumentOutputDTO changeInstrumentMode(String id, String mode, String reason, String userId) {
        // Validate ID format
        if (!ErrorHandler.isValidObjectId(id)) {
            throw new IllegalArgumentException("Invalid ID format");
        }
        
        // Mode change mandatory fields check
        if (mode == null || mode.trim().isEmpty()) {
            throw new IllegalArgumentException("Mode is required for mode change.");
        }
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Reason for mode change is required.");
        }
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID performing the change is required.");
        }
        
        // Mode value check (only 3 allowed statuses)
        validateMode(mode);
        
        //Find existing instrument (Return null if not found/deleted)
        Instrument instrument = instrumentRepository.findByIdAndDeletedIsFalse(id).orElse(null);
        if (instrument == null) return null;
        
        // Skip change if mode is already the same
        if (instrument.getStatus().equals(mode)) {
             return getInstrumentById(instrument.getId());
        }

        String prevStatus = instrument.getStatus();
        instrument.setStatus(mode);
        instrument.setLastModeChange(new Instrument.ModeChange(prevStatus, mode, reason, userId, new Date()));
        instrument.setUpdatedAt(new Date());

        instrumentRepository.save(instrument);
        return getInstrumentById(instrument.getId());
    }


    // Delete instrument (soft delete)
    public boolean deleteInstrument(String id) {
        // Validate ID format
        if (!ErrorHandler.isValidObjectId(id)) {
            throw new IllegalArgumentException("Invalid ID format");
        }
        
        // Find instrument by ID and ensure it's not already deleted.
        Instrument instrument = instrumentRepository.findByIdAndDeletedIsFalse(id)
                .orElse(null);

        if (instrument == null) return false;

        instrument.setDeleted(true);
        instrument.setUpdatedAt(new Date());
        instrumentRepository.save(instrument);

        return true;
    }

    // Inner class for batch request (still needed for external Reagent call)
    public static class IdRequest {
        private List<String> ids;

        public IdRequest(List<String> ids) {
            this.ids = ids;
        }

        public List<String> getIds() {
            return ids;
        }

        public void setIds(List<String> ids) {
            this.ids = ids;
        }
    }
}
