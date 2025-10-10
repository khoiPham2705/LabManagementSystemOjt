package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.client.InstrumentClient;
import com.labmanagement.warehouse.model.Instrument;
import com.labmanagement.warehouse.util.ErrorHandler;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import com.labmanagement.warehouse.repository.InstrumentRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class InstrumentService {

    @Autowired
    private InstrumentRepository instrumentRepository;

    @Autowired
    private InstrumentClient instrumentClient;

    /**
     * Attach reagent details to an instrument
     */
    private Instrument attachReagents(Instrument instrument, List<Object> reagents) {
        instrument.setReagents(reagents); // add a field List<Object> reagents in Instrument
        return instrument;
    }

    /**
     * Create a new instrument
     */
    public Instrument createInstrument(Instrument instrumentData) {
        if (instrumentRepository.findByName(instrumentData.getName()) != null) {
            throw new IllegalArgumentException("Instrument with this name already exists");
        }

        List<String> reagentIds = instrumentData.getReagentIds() != null
                ? instrumentData.getReagentIds()
                : new ArrayList<>();
        List<String> configIds = instrumentData.getConfigurations() != null
                ? instrumentData.getConfigurations().stream()
                    .map(c -> c.getId())
                    .collect(Collectors.toList())
                : new ArrayList<>();

        ErrorHandler.validateArrayObjectIds(reagentIds, "reagentIds");
        ErrorHandler.validateArrayObjectIds(configIds, "configIds");

        Instrument instrument = Instrument.builder()
                .name(instrumentData.getName())
                .status(instrumentData.getStatus() != null ? instrumentData.getStatus() : "Ready")
                .reagentIds(reagentIds)
                .configurations(instrumentData.getConfigurations())
                .lastModeChange(new Instrument.ModeChange(
                        null,
                        instrumentData.getStatus() != null ? instrumentData.getStatus() : "Ready",
                        "Initial creation",
                        instrumentData.getCreatedBy() != null ? instrumentData.getCreatedBy() : "system",
                        new java.util.Date()
                ))
                .build();

        instrumentRepository.save(instrument);
        return getInstrumentById(instrument.getId());
    }

    /**
     * Get all instruments with reagents expanded
     */
    public List<Instrument> getAllInstruments() {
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

        return expanded;
    }

    /**
     * Get instrument by ID
     */
    public Instrument getInstrumentById(String id) {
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

        return attachReagents(instrument, reagents);
    }

    /**
     * Update instrument fields
     */
    public Instrument updateInstrument(String id, Instrument data) {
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
            instrument.setConfigurations(data.getConfigurations());
        }

        instrumentRepository.save(instrument);
        return getInstrumentById(instrument.getId());
    }

    /**
     * Change instrument mode
     */
    public Instrument changeInstrumentMode(String id, String mode, String reason, String userId) {
        Instrument instrument = instrumentRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Instrument not found"));

        List<String> validModes = List.of("Ready", "Maintenance", "Inactive");
        if (!validModes.contains(mode)) throw new IllegalArgumentException("Invalid mode");

        String prevStatus = instrument.getStatus();
        instrument.setStatus(mode);
        instrument.setLastModeChange(new Instrument.ModeChange(prevStatus, mode, reason, userId, new java.util.Date()));

        instrumentRepository.save(instrument);
        return getInstrumentById(instrument.getId());
    }

    /**
     * Delete instrument
     */
    public boolean deleteInstrument(String id) {
        ErrorHandler.validateObjectId(id);
        if (!instrumentRepository.existsById(id)) return false;
        instrumentRepository.deleteById(id);
        return true;
    }

    // Inner class for batch request
    public static class IdRequest {
        private List<String> ids;
        public IdRequest(List<String> ids) { this.ids = ids; }
        public List<String> getIds() { return ids; }
        public void setIds(List<String> ids) { this.ids = ids; }
    }
}
