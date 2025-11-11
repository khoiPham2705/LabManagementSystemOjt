package com.labmanagement.warehouse.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UnitOutputDTO {
    private String id;
    private String unit;
}
