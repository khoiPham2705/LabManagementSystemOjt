package com.example.iam.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Standard API response wrapper")
public class ApiResponse<T> {
    
    @Schema(description = "HTTP status code", example = "200")
    private Integer status;
    
    @Schema(description = "Response message", example = "Operation successful")
    private String message;
    
    @Schema(description = "Response data payload (null for errors without details)")
    private T data;
    
    public static <T> ApiResponse<T> success(Integer status, String message, T data) {
        return new ApiResponse<>(status, message, data);
    }
    
    public static ApiResponse<Void> success(Integer status, String message) {
        return new ApiResponse<>(status, message, null);
    }
    
    public static <T> ApiResponse<T> error(Integer status, String message, T data) {
        return new ApiResponse<>(status, message, data);
    }
    
    public static ApiResponse<Void> error(Integer status, String message) {
        return new ApiResponse<>(status, message, null);
    }
}