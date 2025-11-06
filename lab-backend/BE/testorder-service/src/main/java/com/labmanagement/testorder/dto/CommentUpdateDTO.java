package com.labmanagement.testorder.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CommentUpdateDTO {
    
    @NotBlank(message = "Comment message cannot be empty.")
    private String message;
}