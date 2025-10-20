package com.labmanagement.testorder.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "testorderaccesslogs")
public class TestOrderAccessLog {

    @Id
    private String id;

    private String module; // e.g., "medical-records"
    private String action; // e.g., "view list", "view detail", "update", ...
    private String userId;
    private Date accessedAt = new Date();
    private String description;

    public TestOrderAccessLog() {}

    public TestOrderAccessLog(String module, String userId, String action, String description) {
        this.module = module;
        this.userId = userId;
        this.action = action;
        this.description = description;
        this.accessedAt = new Date();
    }

    // Getters / Setters
    public String getId() { return id; }

    public String getModule() { return module; }
    public void setModule(String module) { this.module = module; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public Date getAccessedAt() { return accessedAt; }
    public void setAccessedAt(Date accessedAt) { this.accessedAt = accessedAt; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}

