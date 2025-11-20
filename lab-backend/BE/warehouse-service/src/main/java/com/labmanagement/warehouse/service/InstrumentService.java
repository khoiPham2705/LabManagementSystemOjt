package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.client.InstrumentClient;
import com.labmanagement.warehouse.dto.ConfigOutputDTO;
import com.labmanagement.warehouse.dto.InstrumentInputDTO;
import com.labmanagement.warehouse.dto.InstrumentOutputDTO;
import com.labmanagement.warehouse.dto.InstrumentUpdateInputDTO;
import com.labmanagement.warehouse.dto.UserOutputDTO;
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
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.Authentication;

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

    // Define the constant messages
    // private static final List<String> VALID_MODES = List.of("Ready", "Inactive", "Maintenance");
    private static final String NAME_REQUIRED_ERROR = "Name is required";
    private static final String REAGENT_REQUIRED_ERROR = "Reagent ID list is required and cannot be empty";
    private static final String CONFIG_REQUIRED_ERROR = "Configuration ID list is required and cannot be empty";
    private static final String USER_REQUIRED_ERROR = "Authenticated user ID is required";
    private static final String STATUS_REQUIRED_ERROR = "Status mode is required";
    private static final String NAME_DUPLICATE_ERROR = "Name's already existed";
    private static final String REASON_REQUIRED_ERROR = "Reasons's required";
    private static final String DEFAULT_SORT_BY = "createdAt";
    private static final String DEFAULT_SORT_DIRECTION = "desc";
    

    /**
     * Validates if a given mode string is one of the allowed operational statuses.
     * Assumes status is optional and defaults to "Ready", so only validates if present.
     */
    // private void validateMode(String mode, Map<String,String> errors) {
    //     if (!StringUtils.hasText(mode)) {
    //         return; // Status is optional, will default to "Ready"
    //     }
    //     String trimmedMode = mode.trim();
    //     if (!VALID_MODES.contains(trimmedMode)) {
    //         // Using 'status' as the key for the DTO/JSON field
    //         errors.put("status", "Status can only be one of these 3: " + String.join(", ", VALID_MODES));
    //     }
    // }

    // User details now come from Gateway headers via GatewayUserUtil
    // No longer need to call IAM service
    private UserOutputDTO fetchUserDetails(String userId) {
        // Return minimal user info - could be expanded with caching if needed
        if (StringUtils.hasText(userId)) {
            return UserOutputDTO.builder()
                    .id(userId)
                    .build();
        }
        return null;
    }

    /**
     * Retrieves the authenticated user's principal (username/ID).
     */
    private String getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            return auth.getPrincipal().toString();
        }
        return null;
    }


    /**
     * Attaches reagent details to the instrument's transient field.
     */
    private Instrument attachReagents(Instrument instrument, List<Object> reagents) {
        instrument.setReagents(reagents);
        return instrument;
    }
    
    /**
     * Attaches configuration details to the instrument's transient field.
     */
    private Instrument attachConfigurations(Instrument instrument, List<Object> configurations) {
        instrument.setConfigurationsDetails(configurations);
        return instrument;
    }


    /**
     * Generates a sequential instrument code (INT-0001, INT-0002, ...).
     */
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

    /**
     * Validates required fields for instrument creation.
     */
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
    validateNoDuplicateIds(data.getReagentIds(), "reagentIds", errors);
    if(!errors.containsKey("reagentIds")){
    validateArrayObjectIds(data.getReagentIds(), "reagentIds", REAGENT_REQUIRED_ERROR, errors);
    }
    if(!errors.containsKey("reagentIds")){
    validateReagentIdsExist(data.getReagentIds(), errors); 
    }

}

if(!errors.containsKey("configurationIds")){
    validateNoDuplicateIds(data.getConfigurations(), "configurationIds", errors);
    if(!errors.containsKey("configurationIds")){
    validateArrayObjectIds(data.getConfigurations(), "configIds", CONFIG_REQUIRED_ERROR, errors);
    }
    if(!errors.containsKey("configurationIds")){
    validateConfigIdsExist(data.getConfigurations(), errors);
    }


}



        
        String name = data.getName().trim();

        Optional<Instrument> duplicate = instrumentRepository.findByNameAndIsDeletedFalse(name);
        if (duplicate.isPresent()) {
            errors.put("name", NAME_DUPLICATE_ERROR);
        }

    }

    /**
 * Checks a list of IDs for duplicate entries.
 */
private void validateNoDuplicateIds(List<String> ids, String fieldName, Map<String, String> errors) {
    if (ids == null || ids.isEmpty()) {
        return; 
    }

    // A Set only holds unique elements.
    long distinctCount = ids.stream()
            .filter(StringUtils::hasText)
            .distinct()
            .count();


    long originalCount = ids.stream()
            .filter(StringUtils::hasText)
            .count();
            
    if (distinctCount != originalCount) {
        errors.put(fieldName, fieldName + " list contains duplicate IDs.");
    }
}


// Inside InstrumentService

private void validateConfigIdsExist(List<String> configIds, Map<String, String> errors) {
    try {
        List<ConfigOutputDTO> foundConfigs = configService.getConfigsByIds(configIds);
        
        if (foundConfigs.size() != configIds.size()) {
            errors.put("configurationIds", "One or more configuration IDs do not exist.");
        }
    } catch (Exception e) {
        System.err.println("Error verifying configuration IDs: " + e.getMessage());
        errors.put("configurationIds", "Failed to verify configuration IDs due to a service error.");
    }
}


// Inside InstrumentService

private void validateReagentIdsExist(List<String> reagentIds, Map<String, String> errors) {
    if (reagentIds.isEmpty()) return;

    try {
        // Get JWT token from SecurityContext
        String jwtToken = null;
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getCredentials() != null) {
            jwtToken = auth.getCredentials().toString();
        }

        // Build WebClient request with Authorization header
        var requestSpec = instrumentClient.getClient()
                .post()
                .uri("/reagents/batch")
                .bodyValue(new IdRequest(reagentIds));

        // Add Authorization header if token exists
        if (jwtToken != null && !jwtToken.isEmpty()) {
            requestSpec = requestSpec.header("Authorization", "Bearer " + jwtToken);
        }

        List<Object> foundReagents = requestSpec
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Object>>() {})
                .block();
        
        if (foundReagents == null || foundReagents.size() != reagentIds.size()) {
            errors.put("reagentIds", "One or more reagent IDs do not exist.");
        }
    } catch (WebClientResponseException e) {
        System.err.println("Error fetching reagents for validation: " + e.getMessage());
        errors.put("reagentIds", "Failed to verify reagent IDs due to an external service error.");
    } catch (Exception e) {
        System.err.println("Error connecting to Reagent service: " + e.getMessage());
        errors.put("reagentIds", "Failed to connect to Reagent service for ID verification.");
    }
}

    /**
     * Validates if all strings in a list are valid MongoDB ObjectIds.
     * Assumes the list is not null and not empty, as the caller handles required checks.
     */
    private void validateArrayObjectIds(List<String> ids, String fieldName, String message, Map<String,String> errors) {
       if (ids == null || ids.isEmpty()) {
           errors.put(fieldName, message);
        }


        List<String> invalidIds = ids.stream()
                .filter(id -> id == null || !ObjectId.isValid(id))
                .collect(Collectors.toList());

        if (!invalidIds.isEmpty()) {
            errors.put(fieldName, "One or more IDs provided in " + fieldName + " are invalid ObjectId formats.");
        }
    }
    
    // Create a new instrument
    public InstrumentOutputDTO createInstrument(InstrumentInputDTO input) {
        Map<String, String> errors = new HashMap<>();
        // validateMode(input.getStatus(), errors);
        validateInstrumentCreation(input, errors);

        String userId = getAuthenticatedUser();
        if (!StringUtils.hasText(userId)) {
            // Use 'createdBy' as the field name for the error key
            throw new InstrumentValidationException("Validation failed", Map.of("createdBy", USER_REQUIRED_ERROR));
        }
String initialStatus = input.getStatus() != null && !input.getStatus().trim().isEmpty() ? input.getStatus() : "Ready";
        if (!errors.isEmpty()) {
            throw new InstrumentValidationException("Validation failed", errors);
        }
        Instrument instrument = Instrument.builder()
                .instrumentCode(generateInstrumentCode())
                .name(input.getName())
                .status(initialStatus)
                .reagentIds(input.getReagentIds())
                .configurations(input.getConfigurations())
                .createdBy(userId)
                .updatedBy(userId)
                .isDeleted(false)
                .createdAt(new Date())
                .updatedAt(new Date())
                .lastModeChange(Instrument.ModeChange.builder()
                .previous(null)
                .newMode(initialStatus)
                .reason("Initial creation")
                .user(userId)
                .time(new Date())
                .build())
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
                        // Get JWT token from SecurityContext
                        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                        String jwtToken = null;
                        if (auth != null && auth.getCredentials() != null) {
                            jwtToken = auth.getCredentials().toString();
                        }

                        var request = instrumentClient.getClient()
                                .post()
                                .uri("/reagents/batch")
                                .bodyValue(new IdRequest(instrument.getReagentIds()));
                        
                        if (jwtToken != null) {
                            request = request.header("Authorization", "Bearer " + jwtToken);
                        }
                        
                        reagents = request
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
                // Get JWT token from SecurityContext
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                String jwtToken = null;
                if (auth != null && auth.getCredentials() != null) {
                    jwtToken = auth.getCredentials().toString();
                }

                var request = instrumentClient.getClient()
                        .post()
                        .uri("/reagents/batch")
                        .bodyValue(new IdRequest(instrument.getReagentIds()));
                
                if (jwtToken != null) {
                    request = request.header("Authorization", "Bearer " + jwtToken);
                }
                
                reagents = request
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
        String userId = getAuthenticatedUser(); 
        
        // Enforce user authentication for update
        if (!StringUtils.hasText(userId)) {
            // Use 'updatedBy' as the field name for the error key
            throw new InstrumentValidationException("Validation failed", Map.of("updatedBy", USER_REQUIRED_ERROR));
        }

    String name = StringUtils.hasText(data.getName()) ? data.getName().trim() : null;
    String status = StringUtils.hasText(data.getStatus()) ? data.getStatus().trim() : null;

    List<String> cleanedReagentIds = (data.getReagentIds() == null) ? null :
        data.getReagentIds().stream()
            .filter(StringUtils::hasText) // remove empty strings
            .toList();

    List<String> cleanedConfigIds = (data.getConfigurations() == null) ? null :
        data.getConfigurations().stream()
            .filter(StringUtils::hasText) // remove empty strings
            .toList();

    boolean noFieldsProvided =
        !StringUtils.hasText(name) &&
        !StringUtils.hasText(status) &&
        (cleanedReagentIds == null || cleanedReagentIds.isEmpty()) &&
        (cleanedConfigIds == null || cleanedConfigIds.isEmpty());

    if (noFieldsProvided) {
        throw new InstrumentValidationException("Validation failed", Map.of("general", "Nothing to update"));
    }

        // Name uniqueness check and update
    if (StringUtils.hasText(name)) {
        if (!name.equals(originalName)) {
            Optional<Instrument> duplicate = instrumentRepository.findByNameAndIsDeletedFalse(name);
            if (duplicate.isPresent()) {
                errors.put("name", NAME_DUPLICATE_ERROR);
            } else {
                instrument.setName(name);
            }
        }
    }
        // Status validation and update
    // if (StringUtils.hasText(status)) {
    //     if (!VALID_MODES.contains(status)) {
    //         errors.put("status", "Status can only be one of these 3: " + String.join(", ", VALID_MODES));
    //     } else {
    //         instrument.setStatus(status);
    //     }
    // }

        // Reagent IDs validation and update
    if (cleanedReagentIds != null) {
        if (!cleanedReagentIds.isEmpty()) {
            validateArrayObjectIds(cleanedReagentIds, "reagentIds", REAGENT_REQUIRED_ERROR, errors);
            instrument.setReagentIds(cleanedReagentIds);
        } else {
            // if explicitly empty list passed, clear field
            instrument.setReagentIds(List.of());
        }
    }

        // Configuration IDs validation and update
    if (cleanedConfigIds != null) {
        if (!cleanedConfigIds.isEmpty()) {
            validateArrayObjectIds(cleanedConfigIds, "configurations", CONFIG_REQUIRED_ERROR, errors);
            instrument.setConfigurations(cleanedConfigIds);
        } else {
            instrument.setConfigurations(List.of());
        }
    }
        
        if (!errors.isEmpty()) {
            throw new InstrumentValidationException("Validation failed", errors);
        }

        // Set auditing fields
        instrument.setUpdatedBy(userId);
        instrument.setUpdatedAt(new Date());

        instrumentRepository.save(instrument);
        return getInstrumentById(instrument.getId());
    }

    // Change instrument mode
    // Removed String userId from signature and retrieve it from context
    public InstrumentOutputDTO changeInstrumentMode(String id, String mode, String reason) {
        ErrorHandler.validateObjectId(id);
        Map<String, String> errors = new HashMap<>();
        String newMode = (mode != null) ? mode.trim() : "";
        String authenticatedUserId = getAuthenticatedUser();

        if (!StringUtils.hasText(authenticatedUserId)) {
            errors.put("user", USER_REQUIRED_ERROR);
        }

        if (!StringUtils.hasText(mode)) {
            errors.put("status", STATUS_REQUIRED_ERROR);
         }
        //   else {
        //     validateMode(newMode, errors);
        // }

        if (!StringUtils.hasText(reason)) {
            errors.put("reason", REASON_REQUIRED_ERROR);
        }

        if (!errors.isEmpty()) {
            throw new InstrumentValidationException("Validation failed", errors);
        }

        Instrument instrument = instrumentRepository.findByIdAndIsDeletedFalse(id).orElse(null);
        if (instrument == null) return null;

        // Prevent update if the status is already the same
        if (instrument.getStatus().equals(newMode)) {
            return getInstrumentById(instrument.getId());
        }

        String prevStatus = instrument.getStatus();
        instrument.setStatus(newMode);
        // Use the authenticated user ID for the mode change log
        instrument.setLastModeChange(new Instrument.ModeChange(prevStatus, newMode, reason, authenticatedUserId, new Date()));
        instrument.setUpdatedBy(authenticatedUserId);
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
