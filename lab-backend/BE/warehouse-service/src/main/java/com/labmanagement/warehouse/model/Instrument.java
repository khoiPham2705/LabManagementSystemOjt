package com.labmanagement.warehouse.model;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import org.springframework.data.annotation.Transient;
import java.util.Date;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Document(collection = "instruments")
@Schema(description = "Represents an instrument used in laboratory operations")
public class Instrument {

    @Id
   @Schema(hidden = true)
    private String id;
    
     @Field("instrumentCode")
    @Schema(hidden = true)
    private String instrumentCode;

    @Field("name")
    @Schema(description = "Name of the instrument", example = "Blood Analyzer Model X")
    private String name;

    @Field("status")
    @Schema(
            description = "Operational status of the instrument",
            example = "Ready",
            allowableValues = {"Ready", "Maintenance", "Inactive"}
    )

    @Builder.Default
    private String status = "Ready";

    @Field("reagentIds")
    @Schema(
            description = "List of reagent IDs associated with this instrument",
            example = "[\"651234abcd1234abcd5678ef\", \"651234abcd1234abcd5678f0\"]"
    )
    private List<String> reagentIds;

    
    @Field("configurations")
    @Schema(description = "List of configuration objects linked to this instrument")
    private List<String> configurations;

    @Field("lastModeChange")
    @Schema(description = "Details about the last mode change event of this instrument")
    private ModeChange lastModeChange;

    @CreatedDate
    @Field("createdAt")
    @Schema(description = "Timestamp when the instrument record was created")
    private Date createdAt;

    @LastModifiedDate
    @Field("updatedAt")
    @Schema(description = "Timestamp when the instrument record was last updated")
    private Date updatedAt;

    @Field("createdBy")
    @Schema(description = "User who created the instrument", example = "admin")
    private String createdBy;

    // @Field("updatedBy")
    // @Schema(description = "User who last updated the instrument record", example = "lab_manager")
    // private String updatedBy;

    @Field("deleted")
    @Builder.Default
    private boolean deleted = false;

    // --- Transient Fields for Inter-Service Communication (NOT PERSISTED) ---

    @Transient
    @Schema(description = "Expanded reagent details fetched from the Reagent service (not persisted in DB)")
    private List<Object> reagents;

    @Transient 
    @Schema(description = "Expanded configuration details fetched from the Configuration service (not persisted in DB)")
    private List<Object> configurationsDetails;


    // -----------------------------
    // Getters and Setters
    // -----------------------------
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getInstrumentCode() { return instrumentCode; }
    public void setInstrumentCode(String instrumentCode) { this.instrumentCode = instrumentCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<String> getReagentIds() { return reagentIds; }
    public void setReagentIds(List<String> reagentIds) { this.reagentIds = reagentIds; }

    public List<String> getConfigurations() { return configurations; }
    public void setConfigurations(List<String> configurations) { this.configurations = configurations; }

    public ModeChange getLastModeChange() { return lastModeChange; }
    public void setLastModeChange(ModeChange lastModeChange) { this.lastModeChange = lastModeChange; }

    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }

    public Date getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Date updatedAt) { this.updatedAt = updatedAt; }

    public List<Object> getReagents() { return reagents; }
    public void setReagents(List<Object> reagents) { this.reagents = reagents; }

    public List<Object> getConfigurationsDetails() { return configurationsDetails; }
    public void setConfigurationsDetails(List<Object> configurationsDetails) { this.configurationsDetails = configurationsDetails; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    // public String getUpdatedBy() { return updatedBy; }
    // public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }

    // -----------------------------
    // Inner class: ModeChange
    // -----------------------------
    @Schema(description = "Information about the last mode change event for the instrument")
    public static class ModeChange {
        @Schema(description = "Previous status of the instrument", example = "Ready")
        private String previous;

        @Field("newMode")
        @Schema(description = "New status after mode change", example = "Maintenance")
        private String newMode;

        @Schema(description = "Reason for changing the instrument mode", example = "Scheduled maintenance")
        private String reason;

        @Schema(description = "Name or ID of the user who performed the mode change", example = "lab_admin")
        private String user;

        @Schema(description = "Timestamp when the mode change occurred", example = "2025-10-09T10:15:00Z")
        private Date time;

        public ModeChange() {}

        public ModeChange(String previous, String newMode, String reason, String user, Date time) {
            this.previous = previous;
            this.newMode = newMode;
            this.reason = reason;
            this.user = user;
            this.time = time;
        }

        public String getPrevious() { return previous; }
        public void setPrevious(String previous) { this.previous = previous; }

        public String getNewMode() { return newMode; }
        public void setNewMode(String newMode) { this.newMode = newMode; }

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }

        public String getUser() { return user; }
        public void setUser(String user) { this.user = user; }

        public Date getTime() { return time; }
        public void setTime(Date time) { this.time = time; }
    }
}
