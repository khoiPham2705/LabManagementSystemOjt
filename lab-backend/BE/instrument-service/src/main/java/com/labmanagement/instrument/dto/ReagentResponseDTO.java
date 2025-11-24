package com.labmanagement.instrument.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReagentResponseDTO {
    private String id;
    private String name;
    private String lotNumber;
    private String lotNumberId;
}
