package com.example.iam.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Document(collection = "privileges")
@Data
public class Privilege {
    
    @Id
    private String id;
    
    @Indexed(unique = true)
    private String privilegeName;
    
    @Indexed(unique = true)
    private String privilegeCode;
    
    private String description;
    
    private Boolean isDefault;
}