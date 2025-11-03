package com.labmanagement.instrument.dto;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ManufacturerOutputDTO {
    private String id;
    private String manufacturer;
}
