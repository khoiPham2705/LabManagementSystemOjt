package com.example.iam.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RoleDTO {
    private String id;
    private String name;
    private String code;
    private String description;
    private Boolean isDefault;
    private List<PrivilegeDTO> privileges;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
}