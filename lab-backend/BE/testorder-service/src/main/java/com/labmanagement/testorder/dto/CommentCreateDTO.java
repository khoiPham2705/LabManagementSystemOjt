package com.labmanagement.testorder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CommentCreateDTO {
    
    @NotBlank(message = "Comment message cannot be empty.")
    private String message;
    

    private String parentId;
}