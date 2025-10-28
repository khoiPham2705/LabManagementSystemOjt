package com.example.iam.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;


@Document(collection = "roles")
@Data
public class Role {
    
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String roleName;
    
    @Indexed(unique = true)
    private String roleCode;
    
    private String roleDescription;
    
    @Field("privileges")
    private List<ObjectId> privilegeIds = new ArrayList<>();
    
    private Boolean isDefault = false;

    @CreatedDate
    private LocalDateTime createdAt;
    
    @LastModifiedDate
    private LocalDateTime updatedAt;
}