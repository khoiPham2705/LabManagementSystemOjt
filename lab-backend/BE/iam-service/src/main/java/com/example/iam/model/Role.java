package com.example.iam.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.ArrayList;
import java.util.List;


@Document(collection = "roles")
@Data
public class Role {
    
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String roleName;
    
    @Indexed(unique = true)
    private String roleCode;
    
    private String description;
    
    @Field("privileges")
    private List<String> privilegeIds = new ArrayList<>();
    
    private Boolean isDefault = false;
}