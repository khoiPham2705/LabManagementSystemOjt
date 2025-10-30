package com.labmanagement.warehouse.model;
import lombok.*;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.annotation.Transient;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "instruments")
public class Instrument {

    @Id
    private String id;
    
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

    private String updatedBy;

    @Builder.Default
    private boolean isDeleted = false;


    @Transient
    private List<Object> reagents;

    @Transient 
    private List<Object> configurationsDetails;

    @Transient
    private Object createdByUser; 
    @Transient
    private Object updatedByUser;


    // -----------------------------
    // Inner class: ModeChange
    // -----------------------------
     @Data
     @NoArgsConstructor
     @AllArgsConstructor
     @Builder
    public static class ModeChange {
        private String previous;

        private String newMode;

        private String reason;

        private String user;

        private Date time;

        @Transient
        private Object userDetails;

         public ModeChange(String previous, String newMode, String reason, String user, Date time) {
        this.previous = previous;
        this.newMode = newMode;
        this.reason = reason;
        this.user = user;
        this.time = time;
    }
    }
}
