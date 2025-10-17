package com.labmanagement.warehouse.model;
import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.Transient;
import java.util.Date;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Document(collection = "instruments")
public class Instrument {

    @Id
   @Schema(hidden = true)
    private String id;
    
    @Schema(hidden = true)
    private String instrumentCode;

    private String name;

    @Builder.Default
    private String status = "Ready";

    private List<String> reagentIds;

    private List<String> configurations;

    private ModeChange lastModeChange;

    @CreatedDate
    private Date createdAt;

    @LastModifiedDate
    private Date updatedAt;

    private String createdBy;

    // @Field("updatedBy")
    // @Schema(description = "User who last updated the instrument record", example = "lab_manager")
    // private String updatedBy;

    @Builder.Default
    private boolean deleted = false;


    @Transient
    private List<Object> reagents;

    @Transient 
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
    public static class ModeChange {
        private String previous;

        private String newMode;

        private String reason;

        private String user;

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
