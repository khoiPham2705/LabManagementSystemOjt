package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.client.InstrumentClient;
import com.labmanagement.warehouse.dto.InstrumentInputDTO;
import com.labmanagement.warehouse.dto.InstrumentOutputDTO;
import com.labmanagement.warehouse.model.Instrument;
import com.labmanagement.warehouse.repository.InstrumentRepository;
import com.labmanagement.warehouse.util.ErrorHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InstrumentService {

    @Autowired
    private InstrumentRepository instrumentRepository;

    @Autowired
    private InstrumentClient instrumentClient;

   
    // Attach reagent details
    private Instrument attachReagents(Instrument instrument, List<Object> reagents) {
        instrument.setReagents(reagents);
        return instrument;
    }


    //Generate instrument code (INT-0001, INT-0002, ...)

    private String generateInstrumentCode() {
        long count = instrumentRepository.count() + 1;
        return String.format("INT-%04d", count);
    }


    //Convert Entity to DTO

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

        return InstrumentOutputDTO.builder()
                .id(instrument.getId())
                .name(instrument.getName())
                .status(instrument.getStatus())
                .reagentIds(instrument.getReagentIds())
                .configurationIds(instrument.getConfigurations())
                .lastModeChange(modeChangeDTO)
                .createdAt(instrument.getCreatedAt())
                .updatedAt(instrument.getUpdatedAt())
                .build();
    }


    // Create a new instrument
    public InstrumentOutputDTO createInstrument(InstrumentInputDTO input) {
        if (instrumentRepository.findByName(input.getName()) != null) {
            throw new IllegalArgumentException("Instrument with this name already exists");
        }

        String code = generateInstrumentCode();

        List<String> reagentIds = input.getReagentIds() != null ? input.getReagentIds() : new ArrayList<>();
        List<String> configIds = input.getConfigurations() != null ? input.getConfigurations() : new ArrayList<>();

        ErrorHandler.validateArrayObjectIds(reagentIds, "reagentIds");
        ErrorHandler.validateArrayObjectIds(configIds, "configurations");

        Instrument instrument = Instrument.builder()
                .instrumentCode(code)
                .name(input.getName())
                .status(input.getStatus() != null ? input.getStatus() : "Ready")
                .reagentIds(reagentIds)
                .configurations(configIds)
                .createdBy(input.getCreatedBy() != null ? input.getCreatedBy() : "system")
                .lastModeChange(new Instrument.ModeChange(
                        null,
                        input.getStatus() != null ? input.getStatus() : "Ready",
                        "Initial creation",
                        input.getCreatedBy() != null ? input.getCreatedBy() : "system",
                        new Date()
                ))
                .build();

        instrumentRepository.save(instrument);
        return getInstrumentById(instrument.getId());
    }

    // Get all instruments
    public List<InstrumentOutputDTO> getAllInstruments() {
        List<Instrument> instruments = instrumentRepository.findAllByOrderByCreatedAtDesc();
        List<Instrument> expanded = new ArrayList<>();

        for (Instrument instrument : instruments) {
            List<Object> reagents = new ArrayList<>();
            if (instrument.getReagentIds() != null && !instrument.getReagentIds().isEmpty()) {
                try {
                    reagents = instrumentClient.getClient()
                            .post()
                            .uri("/reagent/batch")
                            .bodyValue(new IdRequest(instrument.getReagentIds()))
                            .retrieve()
                            .bodyToMono(new ParameterizedTypeReference<List<Object>>() {})
                            .block();
                } catch (WebClientResponseException e) {
                    System.err.println("Error fetching reagents for instrument " + instrument.getId() + ": " + e.getMessage());
                }
            }
            expanded.add(attachReagents(instrument, reagents));
        }

        return expanded.stream().map(this::toDTO).collect(Collectors.toList());
    }


    // Get instrument by ID
    public InstrumentOutputDTO getInstrumentById(String id) {
        ErrorHandler.validateObjectId(id);
        Instrument instrument = instrumentRepository.findById(id).orElse(null);
        if (instrument == null) return null;

        List<Object> reagents = new ArrayList<>();
        if (instrument.getReagentIds() != null && !instrument.getReagentIds().isEmpty()) {
            try {
                reagents = instrumentClient.getClient()
                        .post()
                        .uri("/reagent/batch")
                        .bodyValue(new IdRequest(instrument.getReagentIds()))
                        .retrieve()
                        .bodyToMono(new ParameterizedTypeReference<List<Object>>() {})
                        .block();
            } catch (WebClientResponseException e) {
                System.err.println("Error fetching reagents for instrument " + instrument.getId() + ": " + e.getMessage());
            }
        }

        return toDTO(attachReagents(instrument, reagents));
    }


    // Update instrument fields
    public InstrumentOutputDTO updateInstrument(String id, InstrumentInputDTO data) {
        Instrument instrument = instrumentRepository.findById(id).orElse(null);
        if (instrument == null) return null;

        if (data.getName() != null && !data.getName().equals(instrument.getName())) {
            if (instrumentRepository.findByNameAndIdNot(data.getName(), id) != null) {
                throw new IllegalArgumentException("Instrument with this name already exists");
            }
            instrument.setName(data.getName());
        }

        if (data.getStatus() != null) instrument.setStatus(data.getStatus());

        if (data.getReagentIds() != null) {
            ErrorHandler.validateArrayObjectIds(data.getReagentIds(), "reagentIds");
            instrument.setReagentIds(data.getReagentIds());
        }

        if (data.getConfigurations() != null) {
            ErrorHandler.validateArrayObjectIds(data.getConfigurations(), "configurations");
            instrument.setConfigurations(data.getConfigurations());
        }

        instrumentRepository.save(instrument);
        return getInstrumentById(instrument.getId());
    }

    // Change instrument mode
    public InstrumentOutputDTO changeInstrumentMode(String id, String mode, String reason, String userId) {
        Instrument instrument = instrumentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Instrument not found"));

        List<String> validModes = List.of("Ready", "Maintenance", "Inactive");
        if (!validModes.contains(mode)) throw new IllegalArgumentException("Invalid mode");

        String prevStatus = instrument.getStatus();
        instrument.setStatus(mode);
        instrument.setLastModeChange(new Instrument.ModeChange(prevStatus, mode, reason, userId, new Date()));

        instrumentRepository.save(instrument);
        return getInstrumentById(instrument.getId());
    }


    // Delete instrument and reassign codes
    public boolean deleteInstrument(String id) {
        ErrorHandler.validateObjectId(id);
        if (!instrumentRepository.existsById(id)) return false;

        instrumentRepository.deleteById(id);

        // Renumber instrument codes
        List<Instrument> instruments = instrumentRepository.findAllByOrderByCreatedAtDesc();
        int index = instruments.size();
        for (Instrument instrument : instruments) {
            instrument.setInstrumentCode(String.format("INT-%04d", index--));
            instrumentRepository.save(instrument);
        }

        return true;
    }

    // Inner class for batch request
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
