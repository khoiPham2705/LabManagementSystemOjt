package com.labmanagement.testorder.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
public class InstrumentResponseDTO {
    private String id;
    private String name;
    private String instrumentCode;
    private List<String> reagentIds; 
}