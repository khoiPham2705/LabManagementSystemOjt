package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.client.InstrumentClient;
import com.labmanagement.warehouse.dto.ConfigOutputDTO;
import com.labmanagement.warehouse.dto.InstrumentInputDTO;
import com.labmanagement.warehouse.dto.InstrumentOutputDTO;
import com.labmanagement.warehouse.dto.InstrumentUpdateInputDTO;
import com.labmanagement.warehouse.interfaces.InstrumentInterface;
import com.labmanagement.warehouse.model.Instrument;
import com.labmanagement.warehouse.repository.InstrumentRepository;
import com.labmanagement.warehouse.util.ErrorHandler;
import com.labmanagement.warehouse.util.InstrumentValidationException;


import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.Optional;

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
    private static final String NAME_REQUIRED_ERROR = "Name's required";
    private static final String REAGENT_REQUIRED_ERROR = "Reagent's ID is required";
    private static final String CONFIG_REQUIRED_ERROR = "Config's ID is required";
    private static final String USER_REQUIRED_ERROR = "User's ID is required";
    private static final String STATUS_REQUIRED_ERROR = "Status mode is required";
    private static final String NAME_DUPLICATE_ERROR = "Name's already existed";
    private static final String REASON_REQUIRED_ERROR = "Reasons's required";
    private static final String DEFAULT_SORT_BY = "createdAt";
    private static final String DEFAULT_SORT_DIRECTION = "desc";
    

    /**
     * Validates if a given mode string is one of the allowed operational statuses.
     */
    private void validateMode(String mode, Map<String,String> errors) {
        if (mode == null || mode.trim().isEmpty()) {
            errors.put("mode",STATUS_REQUIRED_ERROR);
        }
        if (!VALID_MODES.contains(mode)) {
            errors.put("mode", "Status can only be one of these 3: " + String.join(", ", VALID_MODES));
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
                .createdBy(instrument.getCreatedBy())
                .updatedBy(instrument.getUpdatedBy())
                .build();
    }

    private void validateInstrumentCreation(InstrumentInputDTO data, Map<String,String> errors){
if(!StringUtils.hasText(data.getName())){
    errors.put("name", NAME_REQUIRED_ERROR);
}
if(data.getReagentIds() == null || data.getReagentIds().isEmpty()){
    errors.put("reagentIds", REAGENT_REQUIRED_ERROR);
}
if(data.getConfigurations() == null || data.getConfigurations().isEmpty()){
    errors.put("configurationIds", CONFIG_REQUIRED_ERROR);
}
if(!errors.containsKey("reagentIds")){
    validateArrayObjectIds(data.getReagentIds(), "reagentIds", REAGENT_REQUIRED_ERROR, errors);
}
if(!errors.containsKey("configurationIds")){
    validateArrayObjectIds(data.getConfigurations(), "configIds", CONFIG_REQUIRED_ERROR, errors);
}

    }

    private static List<String> validateArrayObjectIds(List<String> ids, String fieldName, String errormessage, Map<String,String> errors) {
        if (ids == null || ids.isEmpty()) {
           errors.put(fieldName, errormessage);
        }

        List<String> invalidIds = ids.stream()
                .filter(id -> id == null || !ObjectId.isValid(id))
                .collect(Collectors.toList());

        if (!invalidIds.isEmpty()) {
           errors.put(fieldName, "One or more IDs provided in " + fieldName + " are invalid ObjectId formats.");
        }

        return ids;
    }
    // Create a new instrument
    public InstrumentOutputDTO createInstrument(InstrumentInputDTO input) {

       Map<String, String> errors = new HashMap<>();
        validateMode(input.getStatus(), errors);

        validateInstrumentCreation(input, errors);


        String createdBy = "null"; 
        String updatedBy = "null";
        String initialStatus = input.getStatus() != null && !input.getStatus().trim().isEmpty() ? input.getStatus() : "Ready";
        String name = input.getName().trim();

        Optional<Instrument> duplicate = instrumentRepository.findByNameAndIsDeletedFalse(name);
        
        if(duplicate.isPresent()){
            errors.put("name", NAME_DUPLICATE_ERROR);
        }
         if (!errors.isEmpty()) {
throw new InstrumentValidationException("Validation failed", errors);
}




        Instrument instrument = Instrument.builder()
                .instrumentCode(generateInstrumentCode())
                .name(input.getName())
                .status(initialStatus)
                .reagentIds(input.getReagentIds())
                .configurations(input.getConfigurations())
                .createdBy(createdBy)
                .isDeleted(false)
                .createdAt(new Date())
                .updatedAt(new Date())
                .createdBy(createdBy)
                .updatedBy(updatedBy)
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
    public Page<InstrumentOutputDTO> getAllInstruments() {
     return searchAndSortInstruments(null, DEFAULT_SORT_BY, DEFAULT_SORT_DIRECTION, 0, 10);
    }
@Override
public Page<InstrumentOutputDTO> searchAndSortInstruments(String searchTerm, String sortBy, String sortDirection, int page, int size) {
    String sortField = StringUtils.hasText(sortBy) ? sortBy : DEFAULT_SORT_BY;
    Sort.Direction direction = DEFAULT_SORT_DIRECTION.equalsIgnoreCase(sortDirection)
            ? Sort.Direction.DESC : Sort.Direction.ASC;

    var pageable = PageRequest.of(page, size, Sort.by(direction, sortField));
    Page<Instrument> instrumentPage;

    if (StringUtils.hasText(searchTerm)) {
        instrumentPage = instrumentRepository.searchActiveInstruments(searchTerm.trim(), pageable);
    } else {
        instrumentPage = instrumentRepository.findByIsDeletedFalse(pageable);
    }

    List<InstrumentOutputDTO> dtoList = instrumentPage.getContent().stream()
            .map(instrument -> {
                List<Object> reagents = new ArrayList<>();
                List<Object> configurations = new ArrayList<>();

                // External Reagent call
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

                // Internal Config call
                if (instrument.getConfigurations() != null && !instrument.getConfigurations().isEmpty()) {
                    try {
                        configurations = configService.getConfigsByIds(instrument.getConfigurations()).stream()
                            .collect(Collectors.toList());
                    } catch (Exception e) {
                        System.err.println("Error fetching configurations for instrument " + instrument.getId() + ": " + e.getMessage());
                    }
                }

                // Attach & convert
                Instrument attached = attachReagents(instrument, reagents);
                attached = attachConfigurations(attached, configurations);
                return toDTO(attached);
            })
            .collect(Collectors.toList());

    return new PageImpl<>(dtoList, pageable, instrumentPage.getTotalElements());
}


    // Get instrument by ID
    public InstrumentOutputDTO getInstrumentById(String id) {
        ErrorHandler.validateObjectId(id);
        
        // Find instrument by ID and ensure it's not deleted. Return null if not found.
        Instrument instrument = instrumentRepository.findByIdAndIsDeletedFalse(id).orElse(null);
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
         ErrorHandler.validateObjectId(id);
Optional<Instrument> optionalInstrument = instrumentRepository.findByIdAndIsDeletedFalse(id);
if(optionalInstrument.isEmpty()) return null;
Map<String,String> errors = new HashMap<>();
Instrument instrument = optionalInstrument.get();

String originalName = instrument.getName();
        


        // Name uniqueness check and update
        if(StringUtils.hasText(data.getName())) {
            String newName = data.getName().trim();
            if (!newName.equals(originalName)) {
            Optional<Instrument> duplicate = instrumentRepository.findByNameAndIsDeletedFalse(newName);
                if (duplicate.isPresent()) {
            errors.put("name", NAME_DUPLICATE_ERROR);
                } else {
            instrument.setName(newName);
            }
            }
        }

        if (StringUtils.hasText(data.getStatus())) {
            String newStatus = data.getStatus().trim();
        if (!VALID_MODES.contains(newStatus)) {
         errors.put("status", "Status can only be one of these 3: " + String.join(", ", VALID_MODES));
          } else {
           instrument.setStatus(newStatus);
        }
        }

        if (data.getReagentIds() != null) {
            if (!data.getReagentIds().isEmpty()) {
            validateArrayObjectIds(data.getReagentIds(), "reagentIds", REAGENT_REQUIRED_ERROR, errors );
                instrument.setReagentIds(data.getReagentIds());
                }
            }

        if (data.getConfigurations() != null) {
            if (!data.getConfigurations().isEmpty()) {
            validateArrayObjectIds(data.getConfigurations(), "configIds", CONFIG_REQUIRED_ERROR, errors );
                instrument.setConfigurations(data.getConfigurations());
                } 
            }
            if (!errors.isEmpty()) {
            throw new InstrumentValidationException("Validation failed", errors);
            }

        
        instrument.setUpdatedAt(new Date());

        instrumentRepository.save(instrument);
        return getInstrumentById(instrument.getId());
    }

    // Change instrument mode
    public InstrumentOutputDTO changeInstrumentMode(String id, String mode, String reason, String userId) {
        // Validate ID format
         ErrorHandler.validateObjectId(id);
         Map<String,String> errors = new HashMap<>();
        String newMode = mode.trim();

        // Mode change mandatory fields check
        if (mode == null || mode.trim().isEmpty()) {
            errors.put("mode", STATUS_REQUIRED_ERROR);
        } else if (errors.isEmpty() && newMode != null) {
        validateMode(newMode, errors);
        }
        if (reason == null || reason.trim().isEmpty()) {
           errors.put("reason", REASON_REQUIRED_ERROR);
        }
        if (userId == null || userId.trim().isEmpty()) {
            errors.put("userId", USER_REQUIRED_ERROR);
        }

         if (!errors.isEmpty()) {
         throw new InstrumentValidationException("Validation failed", errors);
        }
        //Find existing instrument (Return null if not found/deleted)
        Instrument instrument = instrumentRepository.findByIdAndIsDeletedFalse(id).orElse(null);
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
        ErrorHandler.validateObjectId(id);
        // Find instrument by ID and ensure it's not already deleted.
        Instrument instrument = instrumentRepository.findByIdAndIsDeletedFalse(id)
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
