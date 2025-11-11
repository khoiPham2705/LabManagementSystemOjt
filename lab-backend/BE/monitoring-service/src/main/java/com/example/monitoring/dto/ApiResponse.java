package com.example.monitoring.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
    
    private Integer status;
    private String message;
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