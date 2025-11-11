package com.example.monitoring.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogEventResponse {
    private String id;
    private String actorId;
    private String actorName;
    private String actorRole;
    private String action;
    private String targetId;
    private String targetType;
    private String description;
    private String ipAddress;
    private String userAgent;
    private String service;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;
}