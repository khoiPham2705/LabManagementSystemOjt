package com.labmanagement.warehouse.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.Date;
import java.util.List;

import org.springframework.boot.autoconfigure.security.SecurityProperties.User;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Output data representing an instrument in the system")
public class InstrumentOutputDTO {

    @Schema(description = "Unique identifier of the instrument", example = "652345abcd1234abcd5678ef")
    private String id;
    
    @Schema(description = "Unique auto-generated code for the instrument", example = "INT-0001")
    private String instrumentCode;

    @Schema(description = "Name of the instrument", example = "Blood Analyzer Model X")
    private String name;

    @Schema(
        description = "Operational status of the instrument",
        example = "Ready",
        allowableValues = {"Ready", "Maintenance", "Inactive"}
    )
    private String status;

    @Schema(
        description = "List of reagent IDs associated with this instrument",
        example = "[\"651234abcd1234abcd5678ef\", \"651234abcd1234abcd5678f0\"]"
    )
    private List<String> reagentIds;

    @Schema(description = "List of configuration IDs linked to this instrument", example = "[\"660123abcd1234abcd5678ef\"]")
    private List<String> configurationIds;

    @Schema(description = "Full details of attached reagents (fetched from instrument-service)")
    private List<Object> reagents; 

    @Schema(description = "Full details of attached configurations (if fetched)")
    private List<Object> configurations; 

    @Schema(description = "Details about the last mode change event of this instrument")
    private ModeChangeDTO lastModeChange;

    @Schema(description = "Timestamp when the instrument record was created", example = "2025-10-09T12:34:56Z")
    private Date createdAt;

    @Schema(description = "Timestamp when the instrument record was last updated", example = "2025-10-09T13:45:22Z")
    private Date updatedAt;

    @Schema(description = "User who created the instrument", example = "admin")
    private UserOutputDTO createdBy;

    @Schema(description = "User who updated the instrument", example = "manager")
    private UserOutputDTO updatedBy;

    // -----------------------------
    // Inner DTO for ModeChange
    // -----------------------------
    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    @Schema(description = "Information about the last mode change event for the instrument")
    public static class ModeChangeDTO {

        @Schema(description = "Previous status of the instrument", example = "Ready")
        private String previous;

        @Schema(description = "New status after mode change", example = "Maintenance")
        private String newMode;

        @Schema(description = "Reason for changing the instrument mode", example = "Scheduled maintenance")
        private String reason;

        @Schema(description = "Name or ID of the user who performed the mode change", example = "lab_admin")
        private UserOutputDTO user;

        @Schema(description = "Timestamp when the mode change occurred", example = "2025-10-09T10:15:00Z")
        private Date time;
    }
}
