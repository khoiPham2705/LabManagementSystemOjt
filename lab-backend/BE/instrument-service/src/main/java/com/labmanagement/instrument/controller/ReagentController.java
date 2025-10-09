package com.labmanagement.instrument.controller;

import com.labmanagement.instrument.model.Reagent;
import com.labmanagement.instrument.service.ReagentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.InvalidDataAccessApiUsageException;

import java.util.List;

@RestController
@RequestMapping("/reagents")
public class ReagentController {

    @Autowired
    private ReagentService reagentService;

    //Create Reagent
    @PostMapping
    public ResponseEntity<?> createReagent(@RequestBody Reagent reagent) {
        try {
            Reagent saved = reagentService.createReagent(reagent);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to create reagent: " + e.getMessage()));
        }
    }

    //Get All Reagents
    @GetMapping
    public ResponseEntity<?> getReagents() {
        try {
            List<Reagent> reagents = reagentService.getAllReagents();
            return ResponseEntity.ok(reagents);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error("Failed to fetch reagents: " + e.getMessage()));
        }
    }

    //Get by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getReagentById(@PathVariable String id) {
        try {
            Reagent reagent = reagentService.getReagentById(id);
            if (reagent == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Reagent not found"));
            return ResponseEntity.ok(reagent);
        } catch (IllegalArgumentException | InvalidDataAccessApiUsageException e) {
            return ResponseEntity.badRequest().body(error("Invalid reagent ID"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error(e.getMessage()));
        }
    }

    //Update Reagent
    @PutMapping("/{id}")
    public ResponseEntity<?> updateReagent(@PathVariable String id, @RequestBody Reagent updatedReagent) {
        try {
            Reagent updated = reagentService.updateReagent(id, updatedReagent);
            if (updated == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Reagent not found"));
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to update reagent: " + e.getMessage()));
        }
    }

    //Delete Reagent
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteReagent(@PathVariable String id) {
        try {
            boolean deleted = reagentService.deleteReagent(id);
            if (!deleted)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error("Reagent not found"));
            return ResponseEntity.ok(success("Reagent deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(error("Failed to delete reagent: " + e.getMessage()));
        }
    }

    //Get multiple reagents by IDs
    @PostMapping("/batch")
    public ResponseEntity<?> getReagentsByIds(@RequestBody IdRequest request) {
        try {
            List<String> ids = request.getIds();

            if (ids == null || ids.isEmpty()) {
                return ResponseEntity.badRequest().body(error("Ids array is required"));
            }

            List<Reagent> reagents = reagentService.getReagentsByIds(ids);
            return ResponseEntity.ok(reagents);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(error("Invalid reagent IDs"));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(error(e.getMessage()));
        }
    }

    //Utility response format
    private static record ErrorResponse(String message) {}
    private static record SuccessResponse(String message) {}

    private ErrorResponse error(String msg) {
        return new ErrorResponse(msg);
    }

    private SuccessResponse success(String msg) {
        return new SuccessResponse(msg);
    }

    //Inner DTO for /batch endpoint
    public static class IdRequest {
        private List<String> ids;

        public List<String> getIds() {
            return ids;
        }

        public void setIds(List<String> ids) {
            this.ids = ids;
        }
    }
}
